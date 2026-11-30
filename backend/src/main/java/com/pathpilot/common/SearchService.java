package com.pathpilot.common;

import com.pathpilot.coding.CodingActivity;
import com.pathpilot.coding.CodingActivityRepository;
import com.pathpilot.job.JobApplication;
import com.pathpilot.job.JobApplicationRepository;
import com.pathpilot.planner.Task;
import com.pathpilot.planner.TaskRepository;
import com.pathpilot.project.Project;
import com.pathpilot.project.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * User-scoped global search across tasks, projects, job applications, and coding practice logs.
 */
@Service
public class SearchService {

    private static final int MAX_PER_CATEGORY = 4;

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final CodingActivityRepository codingActivityRepository;

    public SearchService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            JobApplicationRepository jobApplicationRepository,
            CodingActivityRepository codingActivityRepository
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.codingActivityRepository = codingActivityRepository;
    }

    @Transactional(readOnly = true)
    public SearchResponse search(Long userId, String rawQuery) {
        String normalized = rawQuery == null ? "" : rawQuery.trim();
        if (normalized.isEmpty()) {
            return new SearchResponse("", List.of());
        }
        if (normalized.length() > 80) {
            normalized = normalized.substring(0, 80);
        }
        String needle = normalized.toLowerCase(Locale.ROOT);

        List<SearchItemDto> results = new ArrayList<>();

        taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(userId).stream()
                .filter(task -> matches(needle, task.getTitle(), task.getDescription(), task.getCategory(), task.getNotes()))
                .sorted(Comparator.comparing(Task::getTaskDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(MAX_PER_CATEGORY)
                .map(task -> new SearchItemDto(
                        "TASK",
                        task.getId(),
                        task.getTitle(),
                        (task.getTaskDate() != null ? task.getTaskDate().toString() : "Task")
                                + " · " + readableLabel(task.getCategory()),
                        task.getStatus(),
                        "/app/planner/daily?date=" + task.getTaskDate()
                ))
                .forEach(results::add);

        projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(userId).stream()
                .filter(project -> matches(needle, project.getTitle(), project.getTechStack(), project.getDescription()))
                .limit(MAX_PER_CATEGORY)
                .map(project -> new SearchItemDto(
                        "PROJECT",
                        project.getId(),
                        project.getTitle(),
                        nonBlankOrFallback(project.getTechStack(), "Portfolio project"),
                        project.getStatus(),
                        "/app/projects/" + project.getId()
                ))
                .forEach(results::add);

        jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(userId).stream()
                .filter(job -> matches(needle, job.getCompanyName(), job.getRoleTitle(), job.getLocation(), job.getNotes()))
                .limit(MAX_PER_CATEGORY)
                .map(job -> new SearchItemDto(
                        "JOB",
                        job.getId(),
                        job.getRoleTitle() + " @ " + job.getCompanyName(),
                        (job.getAppliedDate() != null ? "Applied " + job.getAppliedDate() : "Application")
                                + (job.getLocation() != null && !job.getLocation().isBlank() ? " · " + job.getLocation() : ""),
                        job.getStatus(),
                        "/app/projects?tab=applications&jobId=" + job.getId()
                ))
                .forEach(results::add);

        codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(userId).stream()
                .filter(act -> matches(needle, act.getProblemTitle(), act.getTopic(), act.getPlatform(), act.getNotes()))
                .limit(MAX_PER_CATEGORY)
                .map(act -> {
                    String topicFallback = act.getTopic() != null && !act.getTopic().isBlank()
                            ? act.getTopic().trim() + " practice"
                            : "Coding practice";
                    return new SearchItemDto(
                            "CODING",
                            act.getId(),
                            nonBlankOrFallback(act.getProblemTitle(), topicFallback),
                            act.getPlatform() + (act.getTopic() != null && !act.getTopic().isBlank() ? " · " + act.getTopic() : ""),
                            act.getResult(),
                            "/app/coding"
                    );
                })
                .forEach(results::add);

        return new SearchResponse(normalized, results);
    }

    private boolean matches(String needle, String... candidates) {
        for (String value : candidates) {
            if (value != null && value.toLowerCase(Locale.ROOT).contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private String nonBlankOrFallback(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }

    private String readableLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            return "General";
        }
        String lower = raw.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public record SearchResponse(String query, List<SearchItemDto> items) {
    }

    public record SearchItemDto(
            String type,
            Long id,
            String title,
            String subtitle,
            String status,
            String path
    ) {
    }
}
