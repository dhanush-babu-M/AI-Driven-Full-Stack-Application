package com.pathpilot.common;

import com.pathpilot.coding.CodingActivity;
import com.pathpilot.coding.CodingActivityRepository;
import com.pathpilot.job.JobApplication;
import com.pathpilot.job.JobApplicationRepository;
import com.pathpilot.planner.Task;
import com.pathpilot.planner.TaskRepository;
import com.pathpilot.project.Project;
import com.pathpilot.project.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock
    private CodingActivityRepository codingActivityRepository;

    @InjectMocks
    private SearchService searchService;

    @Test
    void returnsEmptyWithoutQueryingRepositoriesWhenQueryBlank() {
        SearchService.SearchResponse response = searchService.search(10L, "   ");
        assertEquals("", response.query());
        assertTrue(response.items().isEmpty());
    }

    @Test
    void filtersMatchesOnlyFromCurrentUserRepositories() {
        Task task = new Task();
        task.setId(5L);
        task.setTitle("Study Spring Security filters");
        task.setCategory("JAVA_LEARNING");
        task.setStatus("PENDING");
        task.setTaskDate(LocalDate.of(2026, 11, 29));

        Project project = new Project();
        project.setId(8L);
        project.setTitle("PathPilot Spring API");
        project.setTechStack("Java, Spring Boot");
        project.setStatus("IN_PROGRESS");

        JobApplication job = new JobApplication();
        job.setId(12L);
        job.setCompanyName("Acme Cloud");
        job.setRoleTitle("Backend Java Engineer");
        job.setAppliedDate(LocalDate.of(2026, 11, 28));
        job.setStatus("APPLIED");

        CodingActivity act = new CodingActivity();
        act.setId(21L);
        act.setProblemTitle("Binary Search Tree");
        act.setTopic("Trees");
        act.setPlatform("LeetCode");
        act.setResult("Solved");

        when(taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(42L)).thenReturn(List.of(task));
        when(projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(42L))
                .thenReturn(List.of(project));
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(42L))
                .thenReturn(List.of(job));
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(42L))
                .thenReturn(List.of(act));

        SearchService.SearchResponse response = searchService.search(42L, "Spring");

        assertEquals(2, response.items().size());
        assertEquals("TASK", response.items().get(0).type());
        assertEquals("/app/planner/daily?date=2026-11-29", response.items().get(0).path());
        assertEquals("PROJECT", response.items().get(1).type());
        assertEquals("/app/projects/8", response.items().get(1).path());

        verify(taskRepository).findAllByUserIdAndDeletedAtUtcIsNull(42L);
        verify(projectRepository).findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(42L);
        verify(jobApplicationRepository).findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(42L);
        verify(codingActivityRepository).findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(42L);
    }

    @Test
    void codingActivityWithoutTitleOrTopicUsesCleanFallbackTitle() {
        CodingActivity act = new CodingActivity();
        act.setId(31L);
        act.setPlatform("LeetCode");
        act.setProblemTitle(null);
        act.setTopic(null);
        act.setResult("Solved");

        when(taskRepository.findAllByUserIdAndDeletedAtUtcIsNull(42L)).thenReturn(List.of());
        when(projectRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByUpdatedAtUtcDescIdDesc(42L)).thenReturn(List.of());
        when(jobApplicationRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByAppliedDateDescIdDesc(42L)).thenReturn(List.of());
        when(codingActivityRepository.findAllByUserIdAndDeletedAtUtcIsNullOrderByActivityDateDescIdDesc(42L))
                .thenReturn(List.of(act));

        SearchService.SearchResponse response = searchService.search(42L, "LeetCode");

        assertEquals(1, response.items().size());
        assertEquals("Coding practice", response.items().get(0).title());
    }
}
