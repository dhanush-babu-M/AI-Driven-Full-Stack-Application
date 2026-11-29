package com.pathpilot.report;

import com.pathpilot.ai.MonthlySummaryService;
import com.pathpilot.coding.CodingActivity;
import com.pathpilot.coding.CodingActivityRepository;
import com.pathpilot.github.GithubEventRepository;
import com.pathpilot.job.JobApplication;
import com.pathpilot.job.JobApplicationRepository;
import com.pathpilot.job.JobFollowupRepository;
import com.pathpilot.job.JobStatusHistoryRepository;
import com.pathpilot.planner.DailyLogRepository;
import com.pathpilot.planner.GoalRepository;
import com.pathpilot.planner.GoalService;
import com.pathpilot.planner.LearningRecord;
import com.pathpilot.planner.LearningRecordRepository;
import com.pathpilot.planner.PeriodBoundaryHelper;
import com.pathpilot.planner.Task;
import com.pathpilot.planner.TaskRepository;
import com.pathpilot.project.Project;
import com.pathpilot.project.ProjectMilestone;
import com.pathpilot.project.ProjectMilestoneRepository;
import com.pathpilot.project.ProjectRepository;
import com.pathpilot.project.ProjectWorklogRepository;
import com.pathpilot.report.dto.ReportDtos.LearningProgressItemDto;
import com.pathpilot.report.dto.ReportDtos.LearningTargetDto;
import com.pathpilot.report.dto.ReportDtos.MonthlyReportResponse;
import com.pathpilot.user.UserProfile;
import com.pathpilot.user.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceTest {

    private UserProfileRepository userProfileRepository;
    private TaskRepository taskRepository;
    private LearningRecordRepository learningRecordRepository;
    private DailyLogRepository dailyLogRepository;
    private CodingActivityRepository codingActivityRepository;
    private GithubEventRepository githubEventRepository;
    private ProjectRepository projectRepository;
    private ProjectMilestoneRepository projectMilestoneRepository;
    private ProjectWorklogRepository projectWorklogRepository;
    private JobApplicationRepository jobApplicationRepository;
    private JobFollowupRepository jobFollowupRepository;
    private JobStatusHistoryRepository jobStatusHistoryRepository;
    private GoalService goalService;
    private GoalRepository goalRepository;
    private MonthlyReportRepository monthlyReportRepository;
    private MonthlySummaryService monthlySummaryService;
    private ReportService reportService;

    private UserProfile profile;
    private final AtomicReference<MonthlyReport> storedReport = new AtomicReference<>();

    @BeforeEach
    void setUp() {
        userProfileRepository = mock(UserProfileRepository.class);
        taskRepository = mock(TaskRepository.class);
        learningRecordRepository = mock(LearningRecordRepository.class);
        dailyLogRepository = mock(DailyLogRepository.class);
        codingActivityRepository = mock(CodingActivityRepository.class);
        githubEventRepository = mock(GithubEventRepository.class);
        projectRepository = mock(ProjectRepository.class);
        projectMilestoneRepository = mock(ProjectMilestoneRepository.class);
        projectWorklogRepository = mock(ProjectWorklogRepository.class);
        jobApplicationRepository = mock(JobApplicationRepository.class);
        jobFollowupRepository = mock(JobFollowupRepository.class);
        jobStatusHistoryRepository = mock(JobStatusHistoryRepository.class);
        goalService = mock(GoalService.class);
        goalRepository = mock(GoalRepository.class);
        monthlyReportRepository = mock(MonthlyReportRepository.class);
        monthlySummaryService = mock(MonthlySummaryService.class);

        reportService = new ReportService(
                userProfileRepository,
                taskRepository,
                learningRecordRepository,
                dailyLogRepository,
                codingActivityRepository,
                githubEventRepository,
                projectRepository,
                projectMilestoneRepository,
                projectWorklogRepository,
                jobApplicationRepository,
                jobFollowupRepository,
                jobStatusHistoryRepository,
                goalService,
                goalRepository,
                monthlyReportRepository,
                monthlySummaryService,
                new ObjectMapper()
        );

        profile = new UserProfile();
        profile.setUserId(1L);
        profile.setFullName("Riya Patel");
        profile.setTimeZone("Asia/Kolkata");
        storedReport.set(null);

        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findAllByUserIdAndTaskDateBetweenAndDeletedAtUtcIsNull(anyLong(), any(), any())).thenReturn(List.of());
        when(taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
        when(learningRecordRepository.findAllByUserIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(anyLong(), any(), any())).thenReturn(List.of());
        when(learningRecordRepository.findAllByUserId(anyLong())).thenReturn(List.of());
        when(dailyLogRepository.findAllByUserIdAndLogDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(dailyLogRepository.findAllByUserId(anyLong())).thenReturn(List.of());
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullAndActivityDateBetweenOrderByActivityDateDescIdDesc(anyLong(), any(), any())).thenReturn(List.of());
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(anyLong())).thenReturn(List.of());
        when(githubEventRepository.findAllByUserIdAndEventDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(githubEventRepository.findAllByUserId(anyLong())).thenReturn(List.of());
        when(projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(anyLong())).thenReturn(List.of());
        when(projectMilestoneRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
        when(projectWorklogRepository.findAllByUserIdAndDeletedAtUtcIsNullAndWorkDateBetweenOrderByWorkDateDescIdDesc(anyLong(), any(), any())).thenReturn(List.of());
        when(projectWorklogRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(anyLong())).thenReturn(List.of());
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullAndAppliedDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(jobFollowupRepository.findAllByUserIdAndDeletedAtUtcIsNullAndDueDateBetweenOrderByDueDateAscIdAsc(anyLong(), any(), any())).thenReturn(List.of());
        when(jobStatusHistoryRepository.findAllByUserIdAndChangedDateBetweenOrderByChangedAtUtcDescIdDesc(anyLong(), any(), any())).thenReturn(List.of());
        when(goalService.listGoals(anyLong(), anyString(), any())).thenReturn(List.of());
        when(goalRepository.findAllByUserIdAndPeriodTypeAndDeletedAtUtcIsNull(anyLong(), anyString())).thenReturn(List.of());
        when(monthlyReportRepository.findAllByUserIdOrderByReportMonthDesc(anyLong())).thenReturn(List.of());
        when(monthlyReportRepository.findByUserIdAndReportMonth(eq(1L), anyString()))
                .thenAnswer(inv -> Optional.ofNullable(storedReport.get())
                        .filter(r -> r.getReportMonth().equals(inv.getArgument(1, String.class))));
        when(monthlyReportRepository.save(any(MonthlyReport.class))).thenAnswer(inv -> {
            MonthlyReport r = inv.getArgument(0);
            if (r.getId() == null) r.setId(10L);
            storedReport.set(r);
            return r;
        });
    }

    @Test
    void monthBoundariesAndTimeZones_resolveCorrectMonthAndAvailableMonths() {
        Instant boundaryUtc = Instant.parse("2026-11-30T19:00:00Z");
        assertEquals(LocalDate.of(2026, 12, 1), PeriodBoundaryHelper.localToday(boundaryUtc, "Asia/Kolkata"));
        assertEquals(LocalDate.of(2026, 11, 30), PeriodBoundaryHelper.localToday(boundaryUtc, "America/New_York"));

        MonthlyReportResponse response = reportService.loadOrComputeReport(1L, "2026-11", false, boundaryUtc);
        assertEquals(LocalDate.of(2026, 11, 1), response.startDate());
        assertEquals(LocalDate.of(2026, 11, 30), response.endDate());
        assertEquals("Asia/Kolkata", response.timeZone());
        assertTrue(response.availableMonths().stream().anyMatch(m -> "2026-12".equals(m.month())));
        assertTrue(response.availableMonths().stream().anyMatch(m -> "2026-11".equals(m.month())));
    }

    @Test
    void noDataMonth_returnsEmptyStatesNullRatesAndNullChangeChips() {
        Project emptyProject = new Project();
        emptyProject.setId(5L);
        emptyProject.setUserId(1L);
        emptyProject.setTitle("PathPilot");
        emptyProject.setStatus("CURRENT");
        when(projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(1L))
                .thenReturn(List.of(emptyProject));

        MonthlyReportResponse report = reportService.getReport(1L, "2026-09");

        assertFalse(report.hasAnyData());
        assertFalse(report.prevMonthHasData());
        assertEquals(0.0, report.statCards().learningHours());
        assertNull(report.statCards().learningHoursChangeVsPrev());
        assertNull(report.statCards().codingSolvedChangeVsPrev());
        assertNull(report.statCards().milestonesCompletedChangeVsPrev());
        assertNull(report.statCards().jobApplicationsChangeVsPrev());
        assertNull(report.tasksSummary().completionRate());
        assertNull(report.codingPractice().activityRate());
        assertEquals(1, report.projectsProgress().size());
        assertNull(report.projectsProgress().get(0).progressPercent());
        assertTrue(report.learningProgress().isEmpty());
        assertTrue(report.technologiesLearned().isEmpty());
    }

    @Test
    void editedLearningRecord_recomputesSnapshotAndMarksUpdatedJustNow() {
        LearningRecord rec = new LearningRecord();
        rec.setId(101L);
        rec.setUserId(1L);
        rec.setRecordDate(LocalDate.of(2026, 11, 10));
        rec.setTopic("Spring Boot");
        rec.setMinutesSpent(60);

        List<LearningRecord> novemberLearnings = new ArrayList<>(List.of(rec));
        when(learningRecordRepository.findAllByUserIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(
                1L, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenAnswer(inv -> List.copyOf(novemberLearnings));
        when(learningRecordRepository.findAllByUserId(1L)).thenAnswer(inv -> List.copyOf(novemberLearnings));

        Instant t1 = Instant.parse("2026-11-28T10:00:00Z");
        MonthlyReportResponse first = reportService.loadOrComputeReport(1L, "2026-11", false, t1);
        assertEquals(1.0, first.statCards().learningHours());
        assertFalse(first.updatedJustNow());

        // User edits past learning record from 60 mins -> 150 mins
        rec.setMinutesSpent(150);

        Instant t2 = Instant.parse("2026-11-29T09:00:00Z");
        MonthlyReportResponse second = reportService.loadOrComputeReport(1L, "2026-11", false, t2);
        assertEquals(2.5, second.statCards().learningHours());
        assertEquals(150, second.statCards().learningMinutes());
        assertTrue(second.updatedJustNow());
        assertEquals(t2, second.lastRecomputedAtUtc());
    }

    @Test
    void previousMonthChangeChips_nullWithoutPrevDataAndPopulatedWithPrevData() {
        CodingActivity novCoding = new CodingActivity();
        novCoding.setId(1L);
        novCoding.setUserId(1L);
        novCoding.setActivityDate(LocalDate.of(2026, 11, 5));
        novCoding.setPlatform("LeetCode");
        novCoding.setResult("Solved");
        novCoding.setProblemsSolved(1);

        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullAndActivityDateBetweenOrderByActivityDateDescIdDesc(
                1L, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(novCoding));

        // Without October coding data -> codingSolvedChangeVsPrev is null
        MonthlyReportResponse withoutPrev = reportService.getReport(1L, "2026-11");
        assertFalse(withoutPrev.prevMonthHasData());
        assertNull(withoutPrev.statCards().codingSolvedChangeVsPrev());

        // Reset cache and add October coding data (2 solved) -> delta should be 1 - 2 = -1
        storedReport.set(null);
        CodingActivity oct1 = new CodingActivity();
        oct1.setId(2L);
        oct1.setUserId(1L);
        oct1.setActivityDate(LocalDate.of(2026, 10, 12));
        oct1.setPlatform("CodingBat");
        oct1.setResult("Solved");
        oct1.setProblemsSolved(1);

        CodingActivity oct2 = new CodingActivity();
        oct2.setId(3L);
        oct2.setUserId(1L);
        oct2.setActivityDate(LocalDate.of(2026, 10, 14));
        oct2.setPlatform("LeetCode");
        oct2.setResult("Solved");
        oct2.setProblemsSolved(1);

        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullAndActivityDateBetweenOrderByActivityDateDescIdDesc(
                1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(oct1, oct2));

        MonthlyReportResponse withPrev = reportService.getReport(1L, "2026-11");
        assertTrue(withPrev.prevMonthHasData());
        assertEquals(-1, withPrev.statCards().codingSolvedChangeVsPrev());
    }

    @Test
    void closedSnapshot_equalsFreshRecomputationAndNeverMutatesWhenUnedited() {
        Task t1 = new Task();
        t1.setId(1L);
        t1.setUserId(1L);
        t1.setTaskDate(LocalDate.of(2026, 10, 4));
        t1.setStatus("COMPLETED");
        t1.setCategory("JAVA_LEARNING");

        Task t2 = new Task();
        t2.setId(2L);
        t2.setUserId(1L);
        t2.setTaskDate(LocalDate.of(2026, 10, 5));
        t2.setStatus("PENDING");
        t2.setCategory("SPRING_BOOT");

        JobApplication app = new JobApplication();
        app.setId(11L);
        app.setUserId(1L);
        app.setCompanyName("Acme");
        app.setRoleTitle("Backend Developer");
        app.setStatus("APPLIED");
        app.setAppliedDate(LocalDate.of(2026, 10, 10));

        ProjectMilestone ms = new ProjectMilestone();
        ms.setId(21L);
        ms.setUserId(1L);
        ms.setProjectId(100L);
        ms.setStatus("COMPLETED");
        ms.setCompletedDate(LocalDate.of(2026, 10, 18));

        when(taskRepository.findAllByUserIdAndTaskDateBetweenAndDeletedAtUtcIsNull(
                1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(t1, t2));
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullAndAppliedDateBetween(
                1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
                .thenReturn(List.of(app));
        when(projectMilestoneRepository.findAllByUserIdAndDeletedAtUtcIsNull(1L))
                .thenReturn(List.of(ms));

        Instant closedAt = Instant.parse("2026-11-01T00:05:00Z");
        MonthlyReportResponse closed = reportService.closeMonthSnapshot(1L, "2026-10", closedAt);
        assertTrue(closed.snapshotClosed());
        assertEquals(closedAt, closed.lastRecomputedAtUtc());

        // Re-opening closed month later without edits returns cached snapshot without saving again
        MonthlyReportRepository saveCheckRepo = monthlyReportRepository;
        MonthlyReportResponse reopened = reportService.loadOrComputeReport(
                1L, "2026-10", false, Instant.parse("2026-11-29T05:00:00Z")
        );
        assertFalse(reopened.updatedJustNow());
        assertEquals(closedAt, reopened.lastRecomputedAtUtc());
        assertEquals(closed.statCards(), reopened.statCards());
        assertEquals(closed.tasksSummary(), reopened.tasksSummary());
        verify(saveCheckRepo).save(any(MonthlyReport.class)); // saved only once during closeMonthSnapshot

        // Fresh recomputation from raw records matches closed snapshot identically
        storedReport.set(null);
        MonthlyReportResponse recomputed = reportService.loadOrComputeReport(1L, "2026-10", false, closedAt);
        assertEquals(closed.statCards(), recomputed.statCards());
        assertEquals(closed.tasksSummary(), recomputed.tasksSummary());
        assertEquals(closed.technologiesLearned(), recomputed.technologiesLearned());
    }

    @Test
    void learningProgress_neverComputesPercentageWithoutDefinedTarget() {
        LearningRecord javaRec = new LearningRecord();
        javaRec.setId(1L);
        javaRec.setUserId(1L);
        javaRec.setRecordDate(LocalDate.of(2026, 11, 3));
        javaRec.setTopic("Java");
        javaRec.setMinutesSpent(150); // 2.5 hrs

        LearningRecord sqlRec = new LearningRecord();
        sqlRec.setId(2L);
        sqlRec.setUserId(1L);
        sqlRec.setRecordDate(LocalDate.of(2026, 11, 4));
        sqlRec.setTopic("SQL");
        sqlRec.setMinutesSpent(90); // 1.5 hrs

        when(learningRecordRepository.findAllByUserIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(
                1L, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(javaRec, sqlRec));

        // Define target only for Java (10.0 hrs); SQL has no target
        profile.setLearningTargetsJson("[{\"topic\":\"Java\",\"targetHours\":10.0}]");

        MonthlyReportResponse report = reportService.getReport(1L, "2026-11");
        LearningProgressItemDto javaItem = report.learningProgress().stream()
                .filter(i -> "Java".equals(i.topic())).findFirst().orElseThrow();
        LearningProgressItemDto sqlItem = report.learningProgress().stream()
                .filter(i -> "SQL".equals(i.topic())).findFirst().orElseThrow();

        assertEquals(2.5, javaItem.recordedHours());
        assertEquals(10.0, javaItem.targetHours());
        assertEquals(25.0, javaItem.percent());

        assertEquals(1.5, sqlItem.recordedHours());
        assertNull(sqlItem.targetHours());
        assertNull(sqlItem.percent());

        List<LearningTargetDto> savedTargets = reportService.updateLearningTargets(
                1L, List.of(new LearningTargetDto("SQL", 5.0))
        );
        assertEquals(1, savedTargets.size());
        assertNotNull(profile.getLearningTargetsJson());
    }
}
