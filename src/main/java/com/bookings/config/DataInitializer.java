package com.bookings.config;

import com.bookings.dto.CreateTaskRequest;
import com.bookings.model.Priority;
import com.bookings.model.Role;
import com.bookings.model.Task;
import com.bookings.model.User;
import com.bookings.repository.UserRepository;
import com.bookings.service.TaskService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TaskService taskService;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, TaskService taskService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.taskService = taskService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(new User("admin", "Asha Admin", passwordEncoder.encode("admin123"), Role.ADMIN));
        User manager = userRepository.save(new User("manager", "Milan Manager", passwordEncoder.encode("manager123"), Role.MANAGER));
        User analyst = userRepository.save(new User("analyst", "Uma Analyst", passwordEncoder.encode("user123"), Role.USER));
        User operator = userRepository.save(new User("operator", "Ravi Operator", passwordEncoder.encode("user123"), Role.USER));

        Task first = createSampleTask("Prepare booking summary", "Compile all Friday bookings for review.", Priority.HIGH, analyst.getId(), admin.getUsername(), 1);
        Task second = createSampleTask("Confirm vendor slot", "Call the venue and verify the booking window.", Priority.MEDIUM, operator.getId(), manager.getUsername(), 2);
        Task third = createSampleTask("Archive old requests", "Move last month's closed items into the archive bucket.", Priority.LOW, analyst.getId(), admin.getUsername(), 3);

        taskService.updateStatus(second.getId(), com.bookings.model.TaskStatus.APPROVED, manager.getUsername());
        taskService.updateStatus(third.getId(), com.bookings.model.TaskStatus.REJECTED, admin.getUsername());
    }

    private Task createSampleTask(String title, String description, Priority priority, Long assignedUserId,
                                  String creatorUsername, int daysAhead) {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setPriority(priority);
        request.setAssignedUserId(assignedUserId);
        request.setTaskDateTime(LocalDateTime.now().plusDays(daysAhead).withMinute(0).withSecond(0).withNano(0));
        return taskService.createTask(request, creatorUsername);
    }
}
