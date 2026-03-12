package com.bookings.service;

import com.bookings.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    public void taskCreated(Task task) {
        LOGGER.info("Notification: task '{}' assigned to {} is pending approval.", task.getTitle(), task.getAssignedUser().getName());
    }

    public void taskDecided(Task task, String managerName) {
        LOGGER.info("Notification: task '{}' was {} by {}.", task.getTitle(), task.getStatus(), managerName);
    }
}
