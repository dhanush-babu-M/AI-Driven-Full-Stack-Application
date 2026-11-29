package com.pathpilot.report;

import com.pathpilot.report.dto.ReportDtos.LearningTargetDto;
import com.pathpilot.report.dto.ReportDtos.MonthlyReportExportDto;
import com.pathpilot.report.dto.ReportDtos.MonthlyReportResponse;
import com.pathpilot.report.dto.ReportDtos.UpdateLearningTargetsRequest;
import com.pathpilot.security.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Monthly Reports & Insights", description = "Reproducible monthly snapshots, AI/rule summary regeneration, JSON export, and per-technology learning targets")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{yearMonth}")
    public MonthlyReportResponse getMonthlyReport(@PathVariable String yearMonth) {
        return reportService.getReport(CurrentUser.id(), yearMonth);
    }

    @PostMapping("/{yearMonth}/regenerate")
    public MonthlyReportResponse regenerateMonthlyReport(@PathVariable String yearMonth) {
        return reportService.regenerateReport(CurrentUser.id(), yearMonth);
    }

    @GetMapping("/{yearMonth}/export")
    public ResponseEntity<MonthlyReportExportDto> exportMonthlyReport(@PathVariable String yearMonth) {
        MonthlyReportExportDto exportDto = reportService.exportReport(CurrentUser.id(), yearMonth);
        String safeMonth = exportDto.report().month();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"pathpilot-monthly-report-" + safeMonth + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(exportDto);
    }

    @PutMapping("/learning-targets")
    public List<LearningTargetDto> updateLearningTargets(@Valid @RequestBody UpdateLearningTargetsRequest request) {
        return reportService.updateLearningTargets(CurrentUser.id(), request.targets());
    }
}
