package com.bookings.controller;

import com.bookings.dto.CreateTaskRequest;
import com.bookings.model.Priority;
import com.bookings.model.Role;
import com.bookings.model.TaskStatus;
import com.bookings.service.TaskService;
import com.bookings.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class WebController {

    private final TaskService taskService;
    private final UserService userService;

    public WebController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) TaskStatus status,
                            @RequestParam(defaultValue = "date") String sort,
                            Model model,
                            Authentication authentication) {
        populateDashboard(model, status, sort, authentication.getName());
        return "dashboard";
    }

    @PostMapping("/tasks")
    public String createTask(@Valid @ModelAttribute("taskForm") CreateTaskRequest request,
                             BindingResult bindingResult,
                             @RequestParam(required = false) TaskStatus status,
                             @RequestParam(defaultValue = "date") String sort,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (bindingResult.hasErrors()) {
            populateDashboard(model, status, sort, authentication.getName());
            return "dashboard";
        }

        taskService.createTask(request, authentication.getName());
        redirectAttributes.addFlashAttribute("message", "Task created successfully.");
        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/{id}/decision")
    public String decide(@PathVariable Long id,
                         @RequestParam TaskStatus decision,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        taskService.updateStatus(id, decision, authentication.getName());
        redirectAttributes.addFlashAttribute("message", "Task updated.");
        return "redirect:/dashboard";
    }

    private void populateDashboard(Model model, TaskStatus status, String sort, String username) {
        var currentUser = userService.findByUsername(username);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isManager", currentUser.getRole() == Role.MANAGER || currentUser.getRole() == Role.ADMIN);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("tasks", taskService.listTasks(status, sort));
        model.addAttribute("pendingCount", taskService.countByStatus(TaskStatus.PENDING));
        model.addAttribute("approvedCount", taskService.countByStatus(TaskStatus.APPROVED));
        model.addAttribute("rejectedCount", taskService.countByStatus(TaskStatus.REJECTED));
        model.addAttribute("calendarEntries", taskService.calendarView());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSort", sort);
        if (!model.containsAttribute("taskForm")) {
            CreateTaskRequest form = new CreateTaskRequest();
            form.setTaskDateTime(LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0));
            model.addAttribute("taskForm", form);
        }
    }
}
