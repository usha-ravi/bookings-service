package com.bookings.controller;

import com.bookings.dto.CreateTaskRequest;
import com.bookings.dto.TaskApprovalRequest;
import com.bookings.dto.TaskResponse;
import com.bookings.model.TaskStatus;
import com.bookings.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskApiController {

    private final TaskService taskService;

    public TaskApiController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request, Authentication authentication) {
        return ResponseEntity.ok(TaskResponse.from(taskService.createTask(request, authentication.getName())));
    }

    @GetMapping
    public List<TaskResponse> list(@RequestParam(required = false) TaskStatus status,
                                   @RequestParam(defaultValue = "date") String sort) {
        return taskService.listTasks(status, sort).stream().map(TaskResponse::from).toList();
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<TaskResponse> approveOrReject(@PathVariable Long id,
                                                        @Valid @RequestBody TaskApprovalRequest request,
                                                        Authentication authentication) {
        return ResponseEntity.ok(TaskResponse.from(taskService.updateStatus(id, request.getStatus(), authentication.getName())));
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<String> export(@RequestParam(required = false) TaskStatus status,
                                         @RequestParam(defaultValue = "date") String sort) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tasks.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(taskService.exportCsv(status, sort));
    }
}
