
package tn.isitcom.devops.unit;

import tn.isitcom.devops.dto.TaskRequest;
import tn.isitcom.devops.exception.TaskNotFoundException;
import tn.isitcom.devops.model.Task;
import tn.isitcom.devops.model.TaskPriority;
import tn.isitcom.devops.model.TaskStatus;
import tn.isitcom.devops.repository.TaskRepository;
import tn.isitcom.devops.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {

        task = new Task();
        task.setId(1L);
        task.setTitle("Learn Jenkins");
        task.setDescription("Study CI/CD");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);
    }

    @Test
    void shouldCreateTask() {

        TaskRequest request = new TaskRequest(
                "Learn Jenkins",
                "Study CI/CD",
                TaskPriority.HIGH
        );

        when(repository.save(any(Task.class)))
                .thenReturn(task);

        Task result = taskService.createTask(request);

        assertNotNull(result);
        assertEquals("Learn Jenkins", result.getTitle());
        assertEquals(TaskPriority.HIGH, result.getPriority());

        verify(repository).save(any(Task.class));
    }

    @Test
    void shouldUseMediumPriorityWhenPriorityIsMissing() {

        TaskRequest request = new TaskRequest(
                "Default priority",
                "No priority specified",
                null
        );

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.createTask(request);

        assertEquals(TaskPriority.MEDIUM, result.getPriority());
    }

    @Test
    void shouldReturnAllTasks() {

        when(repository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertEquals("Learn Jenkins", result.get(0).getTitle());
    }

    @Test
    void shouldReturnTaskById() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExist() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(99L)
        );
    }

    @Test
    void shouldUpdateTaskStatus() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.updateTaskStatus(
                1L,
                TaskStatus.DONE
        );

        assertEquals(TaskStatus.DONE, result.getStatus());
    }

    @Test
    void shouldDeleteTask() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(repository).delete(task);
    }
}
