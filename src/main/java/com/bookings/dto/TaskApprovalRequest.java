package com.bookings.dto;

import com.bookings.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class TaskApprovalRequest {

    @NotNull
    private TaskStatus status;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
