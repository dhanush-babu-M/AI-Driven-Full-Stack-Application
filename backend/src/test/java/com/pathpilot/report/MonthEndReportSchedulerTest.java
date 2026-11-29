package com.pathpilot.report;

import com.pathpilot.planner.NotificationPreferencesRepository;
import com.pathpilot.user.UserProfile;
import com.pathpilot.user.UserProfileRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MonthEndReportSchedulerTest {

    @Test
    void closeFinishedMonthSnapshots_triggersOnFirstDayInEachUsersTimeZone() {
        UserProfileRepository profileRepo = mock(UserProfileRepository.class);
        MonthlyReportRepository reportRepo = mock(MonthlyReportRepository.class);
        NotificationPreferencesRepository prefsRepo = mock(NotificationPreferencesRepository.class);
        ReportService reportService = mock(ReportService.class);

        UserProfile kolkataUser = new UserProfile();
        kolkataUser.setUserId(1L);
        kolkataUser.setTimeZone("Asia/Kolkata"); // 2026-11-30T19:00Z = 2026-12-01 00:30 IST (day 1!)

        UserProfile newYorkUser = new UserProfile();
        newYorkUser.setUserId(2L);
        newYorkUser.setTimeZone("America/New_York"); // 2026-11-30T19:00Z = 2026-11-30 14:00 EST (still Nov 30)

        UserProfile alreadyClosedUser = new UserProfile();
        alreadyClosedUser.setUserId(3L);
        alreadyClosedUser.setTimeZone("Asia/Kolkata");

        MonthlyReport alreadyClosed = new MonthlyReport();
        alreadyClosed.setUserId(3L);
        alreadyClosed.setReportMonth("2026-11");
        alreadyClosed.setSnapshotClosed(true);

        when(profileRepo.findAll()).thenReturn(List.of(kolkataUser, newYorkUser, alreadyClosedUser));
        when(reportRepo.findByUserIdAndReportMonth(1L, "2026-11")).thenReturn(Optional.empty());
        when(reportRepo.findByUserIdAndReportMonth(3L, "2026-11")).thenReturn(Optional.of(alreadyClosed));
        when(prefsRepo.findByUserId(1L)).thenReturn(Optional.empty());

        Instant nowUtc = Instant.parse("2026-11-30T19:00:00Z");
        MonthEndReportScheduler scheduler = new MonthEndReportScheduler(
                profileRepo, reportRepo, prefsRepo, reportService
        );

        int closed = scheduler.closeFinishedMonthSnapshots(nowUtc);

        assertEquals(1, closed);
        verify(reportService).closeMonthSnapshot(1L, "2026-11", nowUtc);
        verify(reportService, never()).closeMonthSnapshot(eq(2L), any(), any());
        verify(reportService, never()).closeMonthSnapshot(eq(3L), any(), any());
    }
}
