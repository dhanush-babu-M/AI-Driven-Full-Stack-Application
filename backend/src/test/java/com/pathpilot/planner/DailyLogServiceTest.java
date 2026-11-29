package com.pathpilot.planner;

import com.pathpilot.planner.dto.DailyLogDtos.DailyLogRequest;
import com.pathpilot.planner.dto.DailyLogDtos.DailyLogResponse;
import com.pathpilot.planner.dto.DailyLogDtos.LearningRecordDto;
import com.pathpilot.planner.dto.DailyLogDtos.LearningRecordRequest;
import com.pathpilot.planner.dto.DailyLogDtos.RestDayRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DailyLogServiceTest {

    private DailyLogRepository dailyLogRepository;
    private LearningRecordRepository learningRecordRepository;
    private RecordHistoryRepository recordHistoryRepository;
    private DailyLogService dailyLogService;

    private final List<DailyLog> logs = new ArrayList<>();
    private final List<LearningRecord> records = new ArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    @BeforeEach
    void setUp() {
        dailyLogRepository = mock(DailyLogRepository.class);
        learningRecordRepository = mock(LearningRecordRepository.class);
        recordHistoryRepository = mock(RecordHistoryRepository.class);
        dailyLogService = new DailyLogService(dailyLogRepository, learningRecordRepository, recordHistoryRepository);

        logs.clear();
        records.clear();

        when(dailyLogRepository.findByUserIdAndLogDate(anyLong(), any(LocalDate.class))).thenAnswer(inv -> {
            Long uid = inv.getArgument(0);
            LocalDate date = inv.getArgument(1);
            return logs.stream().filter(l -> uid.equals(l.getUserId()) && date.equals(l.getLogDate())).findFirst();
        });
        when(dailyLogRepository.save(any(DailyLog.class))).thenAnswer(inv -> {
            DailyLog d = inv.getArgument(0);
            if (d.getId() == null) {
                d.setId(seq.getAndIncrement());
                logs.add(d);
            }
            return d;
        });
        when(learningRecordRepository.findAllByUserIdAndRecordDateOrderByCreatedAtUtcAscIdAsc(anyLong(), any(LocalDate.class)))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    LocalDate date = inv.getArgument(1);
                    return records.stream().filter(r -> uid.equals(r.getUserId()) && date.equals(r.getRecordDate())).toList();
                });
        when(learningRecordRepository.save(any(LearningRecord.class))).thenAnswer(inv -> {
            LearningRecord r = inv.getArgument(0);
            if (r.getId() == null) {
                r.setId(seq.getAndIncrement());
                records.add(r);
            }
            return r;
        });
        when(recordHistoryRepository.save(any(RecordHistory.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void unrecordedDay_returnsUnrecordedNotFailed_andRestDayWritesAudit() {
        LocalDate date = LocalDate.of(2026, 11, 20);
        DailyLogResponse initial = dailyLogService.getByDate(1L, date);
        assertEquals("UNRECORDED", initial.dayStatus());
        assertEquals(0, initial.totalLearningMinutes());

        DailyLogResponse rest = dailyLogService.confirmRestDay(1L, date, new RestDayRequest("Family day"));
        assertEquals("REST_DAY", rest.dayStatus());
        assertEquals("Family day", rest.reflectionNote());
        verify(recordHistoryRepository).save(any(RecordHistory.class));
    }

    @Test
    void createLearningRecord_andUpdateNote_computeMinutesAndTrackHistory() {
        LocalDate date = LocalDate.of(2026, 11, 21);
        LearningRecordDto created = dailyLogService.createLearningRecord(
                1L, new LearningRecordRequest(date, "  Spring Security ", 75, "JWT filter")
        );
        assertEquals("Spring Security", created.topic());
        assertEquals(75, created.minutesSpent());

        DailyLogResponse afterLearning = dailyLogService.getByDate(1L, date);
        assertEquals("RECORDED", afterLearning.dayStatus());
        assertEquals(75, afterLearning.totalLearningMinutes());

        dailyLogService.saveNote(1L, date, new DailyLogRequest("First note"));
        dailyLogService.saveNote(1L, date, new DailyLogRequest("Updated note"));
        verify(recordHistoryRepository).save(any(RecordHistory.class));
    }
}
