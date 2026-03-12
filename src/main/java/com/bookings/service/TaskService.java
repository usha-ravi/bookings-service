package com.bookings.service;

import com.bookings.dto.CreateTaskRequest;
import com.bookings.model.Priority;
import com.bookings.model.Role;
import com.bookings.model.Task;
import com.bookings.model.TaskStatus;
import com.bookings.model.User;
import com.bookings.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public TaskService(TaskRepository taskRepository, UserService userService, NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Task createTask(CreateTaskRequest request, String creatorUsername) {
        User createdBy = userService.findByUsername(creatorUsername);
        User assignedUser = userService.findById(request.getAssignedUserId());

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setTaskDateTime(request.getTaskDateTime());
        task.setPriority(request.getPriority());
        task.setAssignedUser(assignedUser);
        task.setCreatedBy(createdBy);
        task.setStatus(TaskStatus.PENDING);

        Task saved = taskRepository.save(task);
        notificationService.taskCreated(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Task> listTasks(TaskStatus status, String sort) {
        List<Task> tasks = taskRepository.findAll(Sort.by(Sort.Direction.ASC, "taskDateTime"));
        if (status != null) {
            tasks = tasks.stream()
                    .filter(task -> task.getStatus() == status)
                    .toList();
        }

        Comparator<Task> comparator = "priority".equalsIgnoreCase(sort)
                ? Comparator.comparing(Task::getPriority, this::comparePriority).reversed()
                : Comparator.comparing(Task::getTaskDateTime);

        return tasks.stream().sorted(comparator).toList();
    }

    @Transactional
    public Task updateStatus(Long taskId, TaskStatus status, String approverUsername) {
        if (status == TaskStatus.PENDING) {
            throw new IllegalArgumentException("Tasks can only be approved or rejected.");
        }

        User approver = userService.findByUsername(approverUsername);
        if (approver.getRole() != Role.MANAGER && approver.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only a manager or admin can approve or reject tasks.");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));

        task.setStatus(status);
        task.setDecisionDate(LocalDateTime.now());

        Task saved = taskRepository.save(task);
        notificationService.taskDecided(saved, approver.getName());
        return saved;
    }

    @Transactional(readOnly = true)
    public long countByStatus(TaskStatus status) {
        return taskRepository.findAll().stream()
                .filter(task -> task.getStatus() == status)
                .count();
    }

    @Transactional(readOnly = true)
    public Map<LocalDate, List<Task>> calendarView() {
        return taskRepository.findAll(Sort.by(Sort.Direction.ASC, "taskDateTime")).stream()
                .collect(LinkedHashMap::new,
                        (map, task) -> map.computeIfAbsent(task.getTaskDateTime().toLocalDate(), ignored -> new java.util.ArrayList<>()).add(task),
                        LinkedHashMap::putAll);
    }

    @Transactional(readOnly = true)
    public String exportCsv(TaskStatus status, String sort) {
        StringWriter writer = new StringWriter();
        PrintWriter printWriter = new PrintWriter(writer);
        printWriter.println("Id,Title,Description,Status,Priority,Assigned User,Created By,Task Date,Created Date");
        for (Task task : listTasks(status, sort)) {
            printWriter.printf("%d,\"%s\",\"%s\",%s,%s,\"%s\",\"%s\",%s,%s%n",
                    task.getId(),
                    escape(task.getTitle()),
                    escape(task.getDescription()),
                    task.getStatus(),
                    task.getPriority(),
                    escape(task.getAssignedUser().getName()),
                    escape(task.getCreatedBy().getName()),
                    task.getTaskDateTime(),
                    task.getCreatedDate());
        }
        printWriter.flush();
        return writer.toString();
    }

    private int comparePriority(Priority left, Priority right) {
        return Integer.compare(priorityWeight(left), priorityWeight(right));
    }

    private int priorityWeight(Priority priority) {
        return switch (priority) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
        };
    }

    private String escape(String value) {
        return value.replace("\"", "\"\"");
    }
}
