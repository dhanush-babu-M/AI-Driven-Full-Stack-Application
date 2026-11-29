package com.pathpilot.report;

import com.pathpilot.planner.NotificationPreferences;
import com.pathpilot.planner.NotificationPreferencesRepository;
import com.pathpilot.planner.PeriodBoundaryHelper;
import com.pathpilot.user.UserProfile;
import com.pathpilot.user.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Runs hourly to detect the 1st day of a new month in each user's configured time zone
 * and persist a closed snapshot for the finished month.
 */
@Component
public class MonthEndReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonthEndReportScheduler.class);

    private final UserProfileRepository userProfileRepository;
    private final MonthlyReportRepository monthlyReportRepository;
    private final NotificationPreferencesRepository notificationPreferencesRepository;
    private final ReportService reportService;

    public MonthEndReportScheduler(
            UserProfileRepository userProfileRepository,
            MonthlyReportRepository monthlyReportRepository,
            NotificationPreferencesRepository notificationPreferencesRepository,
            ReportService reportService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.monthlyReportRepository = monthlyReportRepository;
        this.notificationPreferencesRepository = notificationPreferencesRepository;
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 5 * * * *")
    public void scheduledMonthEndSnapshot() {
        closeFinishedMonthSnapshots(Instant.now());
    }

    public int closeFinishedMonthSnapshots(Instant nowUtc) {
        List<UserProfile> profiles = userProfileRepository.findAll();
        int closedCount = 0;

        for (UserProfile profile : profiles) {
            Long userId = profile.getUserId();
            if (userId == null) {
                continue;
            }
            String tz = profile.getTimeZone();
            LocalDate userToday = PeriodBoundaryHelper.localToday(nowUtc, tz);
            if (userToday.getDayOfMonth() != 1) {
                continue;
            }

            YearMonth finishedMonth = YearMonth.from(userToday.minusDays(1));
            Optional<MonthlyReport> existing = monthlyReportRepository
                    .findByUserIdAndReportMonth(userId, finishedMonth.toString());
            if (existing.isPresent() && existing.get().isSnapshotClosed()) {
                continue;
            }

            try {
                reportService.closeMonthSnapshot(userId, finishedMonth.toString(), nowUtc);
                closedCount++;
                boolean notifyEnabled = notificationPreferencesRepository.findByUserId(userId)
                        .map(NotificationPreferences::isMonthlyReportReadyEnabled)
                        .orElse(true);
                if (notifyEnabled) {
                    log.info("Closed monthly report snapshot for userId={} month={}", userId, finishedMonth);
                }
            } catch (Exception ex) {
                log.warn("Failed to close monthly report snapshot for userId={} month={}: {}",
                        userId, finishedMonth, ex.getMessage());
            }
        }
        return closedCount;
    }
}
