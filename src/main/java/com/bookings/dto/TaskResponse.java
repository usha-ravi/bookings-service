package com.bookings.dto;

import com.bookings.model.Priority;
import com.bookings.model.Task;
import com.bookings.model.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        Long assignedUserId,
        String assignedUserName,
        String createdByName,
        LocalDateTime taskDateTime,
        LocalDateTime createdDate,
        LocalDateTime decisionDate
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getAssignedUser().getId(),
                task.getAssignedUser().getName(),
                task.getCreatedBy().getName(),
                task.getTaskDateTime(),
                task.getCreatedDate(),
                task.getDecisionDate()
        );
    }
}
