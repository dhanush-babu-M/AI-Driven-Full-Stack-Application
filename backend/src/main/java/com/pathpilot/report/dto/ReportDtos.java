package com.pathpilot.report.dto;

import com.pathpilot.ai.dto.AiDtos.MonthlySummaryResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record LearningTargetDto(
            @NotBlank(message = "Technology/topic name is required.")
            @Size(max = 120, message = "Topic must be 120 characters or fewer.")
            String topic,

            @NotNull(message = "Target hours is required.")
            @DecimalMin(value = "0.5", message = "Target hours must be at least 0.5.")
            @DecimalMax(value = "1000.0", message = "Target hours must be 1000 or fewer.")
            Double targetHours
    ) {
    }

    public record UpdateLearningTargetsRequest(
            @Valid
            @NotNull(message = "Targets list is required.")
            List<LearningTargetDto> targets
    ) {
    }

    public record StatCardsDto(
            double learningHours,
            int learningMinutes,
            int learningEntriesCount,
            Double learningHoursChangeVsPrev,
            int codingAttemptedTotal,
            int codingSolvedCount,
            int codingInProgressCount,
            int codingPracticedCount,
            Integer codingSolvedChangeVsPrev,
            int milestonesCompletedInMonth,
            int milestonesPlannedInMonth,
            Integer milestonesCompletedChangeVsPrev,
            int jobApplicationsSubmitted,
            Integer jobApplicationsChangeVsPrev
    ) {
    }

    public record LearningProgressItemDto(
            String topic,
            double recordedHours,
            int recordedMinutes,
            Double targetHours,
            Double percent,
            String source
    ) {
    }

    public record CodingPlatformSliceDto(
            String platform,
            int entriesCount,
            int solvedCount
    ) {
    }

    public record CodingPracticeSectionDto(
            int totalEntries,
            int solvedCount,
            int attemptedOnlyCount,
            int practicedCount,
            int codingDays,
            int daysInMonth,
            Double activityRate,
            String source,
            List<CodingPlatformSliceDto> platforms
    ) {
    }

    public record ProjectProgressItemDto(
            Long projectId,
            String title,
            String status,
            int completedMilestones,
            int plannedMilestones,
            Double progressPercent,
            int worklogsInMonth,
            int worklogMinutesInMonth
    ) {
    }

    public record MonthlyGoalItemDto(
            Long id,
            String title,
            String categoryLabel,
            int targetCount,
            int doneCount,
            boolean completed,
            String source,
            String calculationNote
    ) {
    }

    public record MonthlyGoalsSectionDto(
            int totalGoals,
            int completedCount,
            List<MonthlyGoalItemDto> goals,
            List<MonthlyGoalItemDto> goalsNotCompleted,
            String source
    ) {
    }

    public record LearningCalendarDayDto(
            LocalDate date,
            int learningMinutes,
            int learningEntries,
            String dayStatus,
            List<String> topics
    ) {
    }

    public record LearningActivitySectionDto(
            int learningDaysCount,
            int daysInMonth,
            double totalHours,
            String source,
            List<LearningCalendarDayDto> calendarDays
    ) {
    }

    public record TasksSummarySectionDto(
            int plannedCount,
            int completedCount,
            int pendingCount,
            int skippedCount,
            int rescheduledCount,
            Double completionRate,
            String formula,
            String source
    ) {
    }

    public record GithubWeekCommitDto(
            String label,
            LocalDate weekStart,
            LocalDate weekEnd,
            int commits,
            int eventsCount
    ) {
    }

    public record GithubActivitySectionDto(
            int totalEvents,
            int totalCommits,
            String source,
            List<GithubWeekCommitDto> weeklyCommits
    ) {
    }

    public record FollowupRecordDto(
            Long id,
            Long jobApplicationId,
            String companyName,
            String roleTitle,
            LocalDate dueDate,
            String status,
            String note
    ) {
    }

    public record InterviewRecordDto(
            Long jobApplicationId,
            String companyName,
            String roleTitle,
            LocalDate interviewDate,
            String currentStatus
    ) {
    }

    public record FollowupsAndInterviewsSectionDto(
            int totalFollowups,
            int completedFollowups,
            int pendingFollowups,
            int interviewsRecorded,
            String source,
            List<FollowupRecordDto> followups,
            List<InterviewRecordDto> interviews
    ) {
    }

    public record PrioritySuggestionDto(
            String text,
            String source,
            String rationale
    ) {
    }

    public record FormulaItemDto(
            String metric,
            String formula,
            String source
    ) {
    }

    public record AvailableMonthDto(
            String month,
            String label,
            boolean hasData
    ) {
    }

    public record MonthlyReportResponse(
            String month,
            String monthLabel,
            LocalDate startDate,
            LocalDate endDate,
            String timeZone,
            String userFullName,
            boolean hasAnyData,
            boolean updatedJustNow,
            boolean snapshotClosed,
            Instant generatedAtUtc,
            Instant lastRecomputedAtUtc,
            String prevMonth,
            boolean prevMonthHasData,
            List<AvailableMonthDto> availableMonths,
            StatCardsDto statCards,
            List<LearningProgressItemDto> learningProgress,
            List<LearningTargetDto> learningTargets,
            CodingPracticeSectionDto codingPractice,
            List<ProjectProgressItemDto> projectsProgress,
            List<String> technologiesLearned,
            MonthlySummaryResponse aiSummary,
            MonthlyGoalsSectionDto monthlyGoals,
            LearningActivitySectionDto learningActivity,
            TasksSummarySectionDto tasksSummary,
            GithubActivitySectionDto githubActivity,
            FollowupsAndInterviewsSectionDto followupsAndInterviews,
            List<PrioritySuggestionDto> nextMonthPriorities,
            List<FormulaItemDto> formulasFootnote
    ) {
    }

    public record MonthlyReportExportDto(
            String exportedBy,
            Instant exportedAtUtc,
            List<String> sourceLegend,
            MonthlyReportResponse report
    ) {
    }
}
