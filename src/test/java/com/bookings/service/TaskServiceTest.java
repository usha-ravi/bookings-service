package com.bookings.service;

import com.bookings.dto.CreateTaskRequest;
import com.bookings.model.Priority;
import com.bookings.model.Role;
import com.bookings.model.Task;
import com.bookings.model.TaskStatus;
import com.bookings.model.User;
import com.bookings.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TaskService taskService;

    private User manager;
    private User analyst;

    @BeforeEach
    void setUp() {
        manager = new User("manager", "Manager", "encoded", Role.MANAGER);
        analyst = new User("analyst", "Analyst", "encoded", Role.USER);
    }

    @Test
    void createTaskSavesPendingTaskAndNotifies() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("New request");
        request.setDescription("Create a booking");
        request.setPriority(Priority.HIGH);
        request.setAssignedUserId(2L);
        request.setTaskDateTime(LocalDateTime.now().plusDays(1));

        when(userService.findByUsername("manager")).thenReturn(manager);
        when(userService.findById(2L)).thenReturn(analyst);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task created = taskService.createTask(request, "manager");

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        verify(notificationService).taskCreated(created);

        assertThat(captor.getValue().getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(captor.getValue().getAssignedUser()).isEqualTo(analyst);
        assertThat(captor.getValue().getCreatedBy()).isEqualTo(manager);
        assertThat(created.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void updateStatusRejectsNonManagerApprover() {
        User regularUser = new User("operator", "Operator", "encoded", Role.USER);
        when(userService.findByUsername("operator")).thenReturn(regularUser);

        assertThatThrownBy(() -> taskService.updateStatus(1L, TaskStatus.APPROVED, "operator"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only a manager or admin");
    }

    @Test
    void listTasksSortsByPriorityDescending() {
        Task low = buildTask("Low", Priority.LOW, TaskStatus.PENDING, LocalDateTime.now().plusDays(3));
        Task high = buildTask("High", Priority.HIGH, TaskStatus.PENDING, LocalDateTime.now().plusDays(2));
        Task medium = buildTask("Medium", Priority.MEDIUM, TaskStatus.APPROVED, LocalDateTime.now().plusDays(1));

        when(taskRepository.findAll(any(Sort.class))).thenReturn(List.of(low, high, medium));

        List<Task> tasks = taskService.listTasks(null, "priority");

        assertThat(tasks).extracting(Task::getTitle).containsExactly("High", "Medium", "Low");
    }

    @Test
    void updateStatusSetsDecisionDateAndSendsNotification() {
        Task task = buildTask("Review", Priority.MEDIUM, TaskStatus.PENDING, LocalDateTime.now().plusDays(2));
        when(userService.findByUsername("manager")).thenReturn(manager);
        when(taskRepository.findById(44L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateStatus(44L, TaskStatus.APPROVED, "manager");

        assertThat(updated.getStatus()).isEqualTo(TaskStatus.APPROVED);
        assertThat(updated.getDecisionDate()).isNotNull();
        verify(notificationService).taskDecided(updated, "Manager");
    }

    private Task buildTask(String title, Priority priority, TaskStatus status, LocalDateTime dateTime) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(title + " description");
        task.setPriority(priority);
        task.setStatus(status);
        task.setAssignedUser(analyst);
        task.setCreatedBy(manager);
        task.setTaskDateTime(dateTime);
        task.setCreatedDate(LocalDateTime.now());
        return task;
    }
}
