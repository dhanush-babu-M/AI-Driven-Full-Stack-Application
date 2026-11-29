package com.pathpilot.security;

import com.pathpilot.ai.AiProposal;
import com.pathpilot.ai.AiProposalRepository;
import com.pathpilot.ai.AiRateLimitFilter;
import com.pathpilot.ai.LlmClient;
import com.pathpilot.coding.CodingActivity;
import com.pathpilot.coding.CodingActivityRepository;
import com.pathpilot.github.ConnectedAccountRepository;
import com.pathpilot.github.GithubEventRepository;
import com.pathpilot.job.JobApplication;
import com.pathpilot.job.JobApplicationRepository;
import com.pathpilot.job.JobFollowup;
import com.pathpilot.job.JobFollowupRepository;
import com.pathpilot.job.JobStatusHistory;
import com.pathpilot.job.JobStatusHistoryRepository;
import com.pathpilot.planner.DailyLogRepository;
import com.pathpilot.planner.Goal;
import com.pathpilot.planner.GoalRepository;
import com.pathpilot.planner.LearningRecord;
import com.pathpilot.planner.LearningRecordRepository;
import com.pathpilot.planner.NotificationPreferencesRepository;
import com.pathpilot.planner.RecordHistory;
import com.pathpilot.planner.RecordHistoryRepository;
import com.pathpilot.planner.Task;
import com.pathpilot.planner.TaskRepository;
import com.pathpilot.planner.WeeklyReviewRepository;
import com.pathpilot.project.Project;
import com.pathpilot.project.ProjectMedia;
import com.pathpilot.project.ProjectMediaRepository;
import com.pathpilot.project.ProjectMilestone;
import com.pathpilot.project.ProjectMilestoneRepository;
import com.pathpilot.project.ProjectRepository;
import com.pathpilot.project.ProjectWorklog;
import com.pathpilot.project.ProjectWorklogRepository;
import com.pathpilot.report.MonthlyReport;
import com.pathpilot.report.MonthlyReportRepository;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end two-user isolation verification across every PathPilot domain:
 * User A cannot read, edit, or delete User B's tasks, goals, coding records,
 * projects, jobs, reports, or AI proposals.
 */
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration,"
                + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration,"
                + "org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration"
})
@ActiveProfiles("local")
class TwoUserIsolationTest {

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
    private final List<Task> tasks = new CopyOnWriteArrayList<>();
    private final List<Goal> goals = new CopyOnWriteArrayList<>();
    private final List<CodingActivity> codings = new CopyOnWriteArrayList<>();
    private final List<Project> projects = new CopyOnWriteArrayList<>();
    private final List<ProjectMilestone> milestones = new CopyOnWriteArrayList<>();
    private final List<ProjectWorklog> worklogs = new CopyOnWriteArrayList<>();
    private final List<ProjectMedia> mediaList = new CopyOnWriteArrayList<>();
    private final List<JobApplication> jobs = new CopyOnWriteArrayList<>();
    private final List<JobFollowup> followups = new CopyOnWriteArrayList<>();
    private final List<LearningRecord> learnings = new CopyOnWriteArrayList<>();
    private final List<AiProposal> proposals = new CopyOnWriteArrayList<>();
    private final List<MonthlyReport> reports = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong(1);

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        authRateLimitFilter.clearAll();
        aiRateLimitFilter.clearAll();
        users.clear();
        profiles.clear();
        tasks.clear();
        goals.clear();
        codings.clear();
        projects.clear();
        milestones.clear();
        worklogs.clear();
        mediaList.clear();
        jobs.clear();
        followups.clear();
        learnings.clear();
        proposals.clear();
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

        when(taskRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return tasks.stream().filter(t -> id.equals(t.getId()) && uid.equals(t.getUserId()) && t.getDeletedAtUtc() == null).findFirst();
        });
        when(taskRepository.findAllByUserIdAndTaskDateBetweenAndDeletedAtUtcIsNull(anyLong(), any(), any())).thenAnswer(inv -> {
            Long uid = inv.getArgument(0);
            LocalDate start = inv.getArgument(1);
            LocalDate end = inv.getArgument(2);
            return tasks.stream().filter(t -> uid.equals(t.getUserId()) && t.getDeletedAtUtc() == null
                    && !t.getTaskDate().isBefore(start) && !t.getTaskDate().isAfter(end)).toList();
        });
        when(taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenAnswer(inv -> {
            Long uid = inv.getArgument(0);
            return tasks.stream().filter(t -> uid.equals(t.getUserId()) && t.getDeletedAtUtc() == null).toList();
        });

        when(goalRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return goals.stream().filter(g -> id.equals(g.getId()) && uid.equals(g.getUserId()) && g.getDeletedAtUtc() == null).findFirst();
        });
        when(goalRepository.findAllByUserIdAndPeriodTypeAndStartDateAndDeletedAtUtcIsNullOrderByIdAsc(anyLong(), anyString(), any()))
                .thenReturn(List.of());
        when(goalRepository.findAllByUserIdAndPeriodTypeAndDeletedAtUtcIsNull(anyLong(), anyString())).thenReturn(List.of());

        when(codingActivityRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return codings.stream().filter(c -> id.equals(c.getId()) && uid.equals(c.getUserId()) && c.getDeletedAtUtc() == null).findFirst();
        });
        when(codingActivityRepository.findByIdAndUserId(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return codings.stream().filter(c -> id.equals(c.getId()) && uid.equals(c.getUserId())).findFirst();
        });
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullAndActivityDateBetweenOrderByActivityDateDescIdDesc(anyLong(), any(), any()))
                .thenReturn(List.of());
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(anyLong()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    return codings.stream().filter(c -> uid.equals(c.getUserId()) && c.getDeletedAtUtc() == null).toList();
                });

        when(projectRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return projects.stream().filter(p -> id.equals(p.getId()) && uid.equals(p.getUserId()) && p.getDeletedAtUtc() == null).findFirst();
        });
        when(projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(anyLong()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    return projects.stream().filter(p -> uid.equals(p.getUserId()) && p.getDeletedAtUtc() == null).toList();
                });
        when(projectMilestoneRepository.findByIdAndUserIdAndProjectIdAndDeletedAtUtcIsNull(anyLong(), anyLong(), anyLong()))
                .thenAnswer(inv -> {
                    Long id = inv.getArgument(0);
                    Long uid = inv.getArgument(1);
                    Long pid = inv.getArgument(2);
                    return milestones.stream().filter(m -> id.equals(m.getId()) && uid.equals(m.getUserId())
                            && pid.equals(m.getProjectId()) && m.getDeletedAtUtc() == null).findFirst();
                });
        when(projectMilestoneRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
        when(projectWorklogRepository.findByIdAndUserIdAndProjectIdAndDeletedAtUtcIsNull(anyLong(), anyLong(), anyLong()))
                .thenAnswer(inv -> {
                    Long id = inv.getArgument(0);
                    Long uid = inv.getArgument(1);
                    Long pid = inv.getArgument(2);
                    return worklogs.stream().filter(w -> id.equals(w.getId()) && uid.equals(w.getUserId())
                            && pid.equals(w.getProjectId()) && w.getDeletedAtUtc() == null).findFirst();
                });
        when(projectWorklogRepository.findAllByUserIdAndDeletedAtUtcIsNullAndWorkDateBetweenOrderByWorkDateDescIdDesc(anyLong(), any(), any()))
                .thenReturn(List.of());
        when(projectWorklogRepository.findAllByUserIdAndDeletedAtUtcIsNull(anyLong())).thenReturn(List.of());
        when(projectMediaRepository.findByIdAndUserIdAndProjectId(anyLong(), anyLong(), anyLong()))
                .thenAnswer(inv -> {
                    Long id = inv.getArgument(0);
                    Long uid = inv.getArgument(1);
                    Long pid = inv.getArgument(2);
                    return mediaList.stream().filter(m -> id.equals(m.getId()) && uid.equals(m.getUserId())
                            && pid.equals(m.getProjectId())).findFirst();
                });

        when(jobApplicationRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return jobs.stream().filter(j -> id.equals(j.getId()) && uid.equals(j.getUserId()) && j.getDeletedAtUtc() == null).findFirst();
        });
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(anyLong()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    return jobs.stream().filter(j -> uid.equals(j.getUserId()) && j.getDeletedAtUtc() == null).toList();
                });
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullAndAppliedDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(jobFollowupRepository.findByIdAndUserIdAndDeletedAtUtcIsNull(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return followups.stream().filter(f -> id.equals(f.getId()) && uid.equals(f.getUserId()) && f.getDeletedAtUtc() == null).findFirst();
        });
        when(jobFollowupRepository.findAllByUserIdAndDeletedAtUtcIsNullAndDueDateBetweenOrderByDueDateAscIdAsc(anyLong(), any(), any()))
                .thenReturn(List.of());
        when(jobStatusHistoryRepository.findAllByUserIdAndChangedDateBetweenOrderByChangedAtUtcDescIdDesc(anyLong(), any(), any()))
                .thenReturn(List.of());

        when(learningRecordRepository.findAllByUserIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(anyLong(), any(), any()))
                .thenAnswer(inv -> {
                    Long uid = inv.getArgument(0);
                    LocalDate start = inv.getArgument(1);
                    LocalDate end = inv.getArgument(2);
                    return learnings.stream().filter(l -> uid.equals(l.getUserId())
                            && !l.getRecordDate().isBefore(start) && !l.getRecordDate().isAfter(end)).toList();
                });
        when(learningRecordRepository.findAllByUserId(anyLong())).thenAnswer(inv -> {
            Long uid = inv.getArgument(0);
            return learnings.stream().filter(l -> uid.equals(l.getUserId())).toList();
        });

        when(dailyLogRepository.findAllByUserIdAndLogDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(dailyLogRepository.findAllByUserId(anyLong())).thenReturn(List.of());
        when(githubEventRepository.findAllByUserIdAndEventDateBetween(anyLong(), any(), any())).thenReturn(List.of());
        when(githubEventRepository.findAllByUserId(anyLong())).thenReturn(List.of());

        when(aiProposalRepository.findByIdAndUserId(anyLong(), anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            Long uid = inv.getArgument(1);
            return proposals.stream().filter(p -> id.equals(p.getId()) && uid.equals(p.getUserId())).findFirst();
        });

        when(monthlyReportRepository.findByUserIdAndReportMonth(anyLong(), anyString())).thenAnswer(inv -> {
            Long uid = inv.getArgument(0);
            String m = inv.getArgument(1);
            return reports.stream().filter(r -> uid.equals(r.getUserId()) && m.equals(r.getReportMonth())).findFirst();
        });
        when(monthlyReportRepository.findAllByUserIdOrderByReportMonthDesc(anyLong())).thenReturn(List.of());
        when(monthlyReportRepository.save(any(MonthlyReport.class))).thenAnswer(inv -> {
            MonthlyReport r = inv.getArgument(0);
            if (r.getId() == null) {
                r.setId(seq.getAndIncrement());
                reports.add(r);
            }
            return r;
        });
        when(recordHistoryRepository.save(any(RecordHistory.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void userA_cannotReadEditOrDeleteUserBsResourcesAcrossAllModules() throws Exception {
        Cookie cookieA = registerAndLogin("usera@isolation.test", "9876511111", "User A");
        Cookie cookieB = registerAndLogin("userb@isolation.test", "9876522222", "User B");
        Long userBId = users.values().stream()
                .filter(u -> u.getEmail().equals("userb@isolation.test"))
                .findFirst().orElseThrow().getId();

        // Seed User B's owned entities across all 7 domains
        Task bTask = new Task();
        bTask.setId(101L);
        bTask.setUserId(userBId);
        bTask.setTitle("User B secret task");
        bTask.setTaskDate(LocalDate.of(2026, 11, 20));
        bTask.setCategory("JAVA_LEARNING");
        bTask.setStatus("PENDING");
        tasks.add(bTask);

        Goal bGoal = new Goal();
        bGoal.setId(102L);
        bGoal.setUserId(userBId);
        bGoal.setTitle("User B secret goal");
        bGoal.setPeriodType("MONTH");
        bGoal.setStartDate(LocalDate.of(2026, 11, 1));
        bGoal.setTargetDate(LocalDate.of(2026, 11, 30));
        goals.add(bGoal);

        CodingActivity bCoding = new CodingActivity();
        bCoding.setId(103L);
        bCoding.setUserId(userBId);
        bCoding.setActivityDate(LocalDate.of(2026, 11, 20));
        bCoding.setPlatform("LeetCode");
        bCoding.setProblemTitle("LRU Cache");
        codings.add(bCoding);

        Project bProject = new Project();
        bProject.setId(104L);
        bProject.setUserId(userBId);
        bProject.setTitle("User B Private Repo");
        projects.add(bProject);

        ProjectMilestone bMilestone = new ProjectMilestone();
        bMilestone.setId(105L);
        bMilestone.setUserId(userBId);
        bMilestone.setProjectId(bProject.getId());
        bMilestone.setTitle("Private milestone");
        milestones.add(bMilestone);

        ProjectWorklog bWorklog = new ProjectWorklog();
        bWorklog.setId(106L);
        bWorklog.setUserId(userBId);
        bWorklog.setProjectId(bProject.getId());
        bWorklog.setWorkDate(LocalDate.of(2026, 11, 20));
        bWorklog.setSummary("Private worklog");
        worklogs.add(bWorklog);

        ProjectMedia bMedia = new ProjectMedia();
        bMedia.setId(107L);
        bMedia.setUserId(userBId);
        bMedia.setProjectId(bProject.getId());
        bMedia.setMediaType(ProjectMedia.TYPE_VIDEO_LINK);
        bMedia.setVideoUrl("https://example.com/demo");
        mediaList.add(bMedia);

        JobApplication bJob = new JobApplication();
        bJob.setId(108L);
        bJob.setUserId(userBId);
        bJob.setCompanyName("Secret Corp");
        bJob.setRoleTitle("Java Dev");
        bJob.setAppliedDate(LocalDate.of(2026, 11, 18));
        bJob.setAiJdAnalysisJson("{\"source\":\"RULE\",\"requiredSkills\":[\"Java\"],\"niceToHave\":[],\"matchedSkills\":[],\"gaps\":[],\"weakAreas\":[],\"preparationChecklist\":[],\"recommendedProjectsToShow\":[]}");
        jobs.add(bJob);

        JobFollowup bFollowup = new JobFollowup();
        bFollowup.setId(109L);
        bFollowup.setUserId(userBId);
        bFollowup.setJobApplicationId(bJob.getId());
        bFollowup.setDueDate(LocalDate.of(2026, 11, 25));
        followups.add(bFollowup);

        LearningRecord bLearning = new LearningRecord();
        bLearning.setId(110L);
        bLearning.setUserId(userBId);
        bLearning.setRecordDate(LocalDate.of(2026, 11, 20));
        bLearning.setTopic("System Design");
        bLearning.setMinutesSpent(180);
        learnings.add(bLearning);

        AiProposal bProposal = new AiProposal();
        bProposal.setId(111L);
        bProposal.setUserId(userBId);
        bProposal.setTitle("User B AI proposal");
        bProposal.setProposalDate(LocalDate.of(2026, 11, 20));
        bProposal.setProposedPayload("{\"title\":\"User B AI proposal\"}");
        proposals.add(bProposal);

        // 1. Tasks: User A cannot read history, edit, change status, or delete User B's task
        mockMvc.perform(get("/api/tasks/" + bTask.getId() + "/history").cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/tasks/" + bTask.getId()).cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Hacked\",\"taskDate\":\"2026-11-20\",\"category\":\"JAVA_LEARNING\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/tasks/" + bTask.getId() + "/status").cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/tasks/" + bTask.getId()).cookie(cookieA)).andExpect(status().isNotFound());

        // 2. Goals: User A cannot edit, delete, or carry forward User B's goal
        mockMvc.perform(put("/api/goals/" + bGoal.getId()).cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Hacked\",\"category\":\"OTHER\",\"scope\":\"MONTH\",\"periodStart\":\"2026-11-01\",\"targetCount\":5,\"doneCount\":1}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/goals/" + bGoal.getId()).cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/goals/carry-forward").cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"goalIds\":[" + bGoal.getId() + "],\"targetPeriodStart\":\"2026-12-01\"}"))
                .andExpect(status().isNotFound());

        // 3. Coding records: User A cannot read history, edit, or delete User B's coding record
        mockMvc.perform(get("/api/coding/" + bCoding.getId() + "/history").cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/coding/" + bCoding.getId()).cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activityDate\":\"2026-11-20\",\"platform\":\"LeetCode\",\"problemTitle\":\"Hacked\",\"result\":\"Solved\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/coding/" + bCoding.getId()).cookie(cookieA)).andExpect(status().isNotFound());

        // 4. Projects, milestones, worklogs, and media
        mockMvc.perform(get("/api/projects/" + bProject.getId()).cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/projects/" + bProject.getId()).cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Hacked\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/projects/" + bProject.getId()).cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/projects/" + bProject.getId() + "/milestones/" + bMilestone.getId()).cookie(cookieA))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/projects/" + bProject.getId() + "/worklogs/" + bWorklog.getId()).cookie(cookieA))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/projects/" + bProject.getId() + "/media/" + bMedia.getId()).cookie(cookieA))
                .andExpect(status().isNotFound());

        // 5. Jobs & follow-ups
        mockMvc.perform(get("/api/jobs/" + bJob.getId()).cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/jobs/" + bJob.getId()).cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"companyName\":\"Hacked\",\"roleTitle\":\"Dev\",\"appliedDate\":\"2026-11-18\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/jobs/" + bJob.getId() + "/status").cookie(cookieA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/jobs/" + bJob.getId()).cookie(cookieA)).andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/jobs/followups/" + bFollowup.getId() + "/done").cookie(cookieA))
                .andExpect(status().isNotFound());

        // 6. Reports: User B has 3.0 learning hours; User A's report for the same month sees 0.0
        mockMvc.perform(get("/api/reports/2026-11").cookie(cookieB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statCards.learningHours").value(3.0));
        mockMvc.perform(get("/api/reports/2026-11").cookie(cookieA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasAnyData").value(false))
                .andExpect(jsonPath("$.statCards.learningHours").value(0.0));

        // 7. AI proposals & saved JD analyses
        mockMvc.perform(post("/api/ai/proposals/" + bProposal.getId() + "/approve").cookie(cookieA))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/ai/proposals/" + bProposal.getId() + "/reject").cookie(cookieA))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/ai/jd-analysis/" + bJob.getId()).cookie(cookieA))
                .andExpect(status().isNotFound());

        // 8. Global Search (/api/search): User B finds owned records; User A gets zero hits
        for (String term : List.of("secret task", "Private Repo", "Secret Corp", "LRU Cache")) {
            mockMvc.perform(get("/api/search").param("q", term).cookie(cookieB))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items.length()").value(1));
            mockMvc.perform(get("/api/search").param("q", term).cookie(cookieA))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items.length()").value(0));
        }
    }

    private Cookie registerAndLogin(String email, String phone, String fullName) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", fullName,
                                "phone", phone,
                                "email", email,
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
