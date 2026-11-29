package com.pathpilot.report;

import com.pathpilot.ai.AiProposalRepository;
import com.pathpilot.ai.AiRateLimitFilter;
import com.pathpilot.ai.LlmClient;
import com.pathpilot.coding.CodingActivityRepository;
import com.pathpilot.github.ConnectedAccountRepository;
import com.pathpilot.github.GithubEventRepository;
import com.pathpilot.job.JobApplicationRepository;
import com.pathpilot.job.JobFollowupRepository;
import com.pathpilot.job.JobStatusHistoryRepository;
import com.pathpilot.planner.DailyLogRepository;
import com.pathpilot.planner.GoalRepository;
import com.pathpilot.planner.LearningRecord;
import com.pathpilot.planner.LearningRecordRepository;
import com.pathpilot.planner.NotificationPreferencesRepository;
import com.pathpilot.planner.RecordHistoryRepository;
import com.pathpilot.planner.TaskRepository;
import com.pathpilot.planner.WeeklyReviewRepository;
import com.pathpilot.project.ProjectMediaRepository;
import com.pathpilot.project.ProjectMilestoneRepository;
import com.pathpilot.project.ProjectRepository;
import com.pathpilot.project.ProjectWorklogRepository;
import com.pathpilot.security.AuthRateLimitFilter;
import com.pathpilot.user.User;
import com.pathpilot.user.UserProfile;
import com.pathpilot.user.UserProfileRepository;
import com.pathpilot.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration,"
                + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration,"
                + "org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration"
})
@ActiveProfiles("local")
class ReportIntegrationTest {

    @Autowired private WebApplicationContext context;
    @Autowired private AuthRateLimitFilter authRateLimitFilter;
    @Autowired private AiRateLimitFilter aiRateLimitFilter;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private UserProfileRepository userProfileRepository;
    @MockitoBean private TaskRepository taskRepository;
    @MockitoBean private DailyLogRepository dailyLogRepository;
    @MockitoBean private LearningRecordRepository learningRecordRepository;
    @MockitoBean private RecordHistoryRepository recordHistoryRepository;
    @MockitoBean private GoalRepository goalRepository;
    @MockitoBean private WeeklyReviewRepository weeklyReviewRepository;
    @MockitoBean private NotificationPreferencesRepository notificationPreferencesRepository;
    @MockitoBean private CodingActivityRepository codingActivityRepository;
    @MockitoBean private GithubEventRepository githubEventRepository;
    @MockitoBean private ConnectedAccountRepository connectedAccountRepository;
    @MockitoBean private ProjectRepository projectRepository;
    @MockitoBean private ProjectMilestoneRepository projectMilestoneRepository;
    @MockitoBean private ProjectWorklogRepository projectWorklogRepository;
    @MockitoBean private ProjectMediaRepository projectMediaRepository;
    @MockitoBean private JobApplicationRepository jobApplicationRepository;
    @MockitoBean private JobFollowupRepository jobFollowupRepository;
    @MockitoBean private JobStatusHistoryRepository jobStatusHistoryRepository;
    @MockitoBean private AiProposalRepository aiProposalRepository;
    @MockitoBean private MonthlyReportRepository monthlyReportRepository;
    @MockitoBean private LlmClient llmClient;

    private MockMvc mockMvc;
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<Long, UserProfile> profiles = new ConcurrentHashMap<>();
    private final List<LearningRecord> learnings = new CopyOnWriteArrayList<>();
    private final List<MonthlyReport> reports = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        authRateLimitFilter.clearAll();
        aiRateLimitFilter.clearAll();
        users.clear();
        profiles.clear();
        learnings.clear();
        reports.clear();

        when(llmClient.isConfigured()).thenReturn(false);

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenAnswer(inv ->
                users.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(inv.getArgument(0, String.class))));
        when(userRepository.existsByPhone(anyString())).thenAnswer(inv ->
                users.values().stream().anyMatch(u -> u.getPhone().equals(inv.getArgument(0, String.class))));
        when(userRepository.findByEmailIgnoreCase(anyString())).thenAnswer(inv ->
                users.values().stream().filter(u -> u.getEmail().equalsIgnoreCase(inv.getArgument(0, String.class))).findFirst());
        when(userRepository.findById(anyLong())).thenAnswer(inv -> Optional.ofNullable(users.get(inv.getArgument(0, Long.class))));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            if (u.getId() == null) u.setId(seq.getAndIncrement());
            users.put(u.getId(), u);
            return u;
        });

        when(userProfileRepository.findByUserId(anyLong())).thenAnswer(inv ->
                Optional.ofNullable(profiles.get(inv.getArgument(0, Long.class))));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(inv -> {
            UserProfile p = inv.getArgument(0);
            if (p.getId() == null) p.setId(seq.getAndIncrement());
            profiles.put(p.getUserId(), p);
            return p;
        });

        when(taskRepository.findAllByUserIdAndTaskDateBetweenAndDeletedAtUtcIsNull(anyLong(), any(), any())).thenReturn(List.of());
        when(taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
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
        when(goalRepository.findAllByUserIdAndPeriodTypeAndStartDateAndDeletedAtUtcIsNullOrderByIdAsc(anyLong(), anyString(), any())).thenReturn(List.of());
        when(goalRepository.findAllByUserIdAndPeriodTypeAndDeletedAtUtcIsNull(anyLong(), anyString())).thenReturn(List.of());

        when(learningRecordRepository.findAllByUserIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(anyLong(), any(), any()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    LocalDate start = inv.getArgument(1);
                    LocalDate end = inv.getArgument(2);
                    return learnings.stream()
                            .filter(l -> uid.equals(l.getUserId()) && !l.getRecordDate().isBefore(start) && !l.getRecordDate().isAfter(end))
                            .toList();
                });
        when(learningRecordRepository.findAllByUserId(anyLong()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    return learnings.stream().filter(l -> uid.equals(l.getUserId())).toList();
                });

        when(monthlyReportRepository.findByUserIdAndReportMonth(anyLong(), anyString()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    String m = inv.getArgument(1);
                    return reports.stream().filter(r -> uid.equals(r.getUserId()) && m.equals(r.getReportMonth())).findFirst();
                });
        when(monthlyReportRepository.findAllByUserIdOrderByReportMonthDesc(anyLong()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    return reports.stream().filter(r -> uid.equals(r.getUserId())).toList();
                });
        when(monthlyReportRepository.save(any(MonthlyReport.class))).thenAnswer(inv -> {
            MonthlyReport r = inv.getArgument(0);
            if (r.getId() == null) {
                r.setId(seq.getAndIncrement());
                reports.add(r);
            }
            return r;
        });
    }

    @Test
    void monthlyReportEndpoints_enforceAuthIsolationExportRecomputeAndRateLimit() throws Exception {
        // 1. Unauthenticated request blocked
        mockMvc.perform(get("/api/reports/2026-11"))
                .andExpect(status().isUnauthorized());

        Cookie userACookie = registerAndGetCookie("usera@pathpilot.local", "9876500011", "User A");
        Cookie userBCookie = registerAndGetCookie("userb@pathpilot.local", "9876500012", "User B");

        // 2. Invalid month returns 400
        mockMvc.perform(get("/api/reports/2026-13").cookie(userACookie))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        // 3. Seed learning record for User A in 2026-11
        LearningRecord rec = new LearningRecord();
        rec.setId(seq.getAndIncrement());
        rec.setUserId(users.values().stream().filter(u -> u.getEmail().equals("usera@pathpilot.local")).findFirst().orElseThrow().getId());
        rec.setRecordDate(LocalDate.of(2026, 11, 15));
        rec.setTopic("Java");
        rec.setMinutesSpent(120);
        learnings.add(rec);

        mockMvc.perform(get("/api/reports/2026-11").cookie(userACookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statCards.learningHours").value(2.0))
                .andExpect(jsonPath("$.learningProgress[0].topic").value("Java"))
                .andExpect(jsonPath("$.learningProgress[0].percent").isEmpty())
                .andExpect(jsonPath("$.updatedJustNow").value(false));

        // 4. User B sees isolated empty report
        mockMvc.perform(get("/api/reports/2026-11").cookie(userBCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasAnyData").value(false))
                .andExpect(jsonPath("$.statCards.learningHours").value(0.0));

        // 5. Setting learning target unlocks percent on Learning Progress
        mockMvc.perform(put("/api/reports/learning-targets")
                        .cookie(userACookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targets\":[{\"topic\":\"Java\",\"targetHours\":10.0}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].topic").value("Java"));

        mockMvc.perform(get("/api/reports/2026-11").cookie(userACookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.learningProgress[0].percent").value(20.0))
                .andExpect(jsonPath("$.updatedJustNow").value(true));

        // 6. Export endpoint returns downloadable JSON with source legend
        mockMvc.perform(get("/api/reports/2026-11/export").cookie(userACookie))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("pathpilot-monthly-report-2026-11.json")))
                .andExpect(jsonPath("$.sourceLegend").isArray())
                .andExpect(jsonPath("$.report.month").value("2026-11"));

        // 7. Regenerate endpoint works and enforces per-user AI rate limit (10 per 60s)
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/reports/2026-11/regenerate").cookie(userACookie))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.aiSummary.source").value("RULE"));
        }
        mockMvc.perform(post("/api/reports/2026-11/regenerate").cookie(userACookie))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("AI_RATE_LIMIT_EXCEEDED"));
    }

    private Cookie registerAndGetCookie(String email, String phone, String fullName) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", fullName,
                                "email", email,
                                "phone", phone,
                                "password", "SecurePass123",
                                "confirmPassword", "SecurePass123"
                        ))))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", email,
                                "password", "SecurePass123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        String setCookie = login.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        String token = setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';'));
        return new Cookie("pathpilot_token", token);
    }
}
