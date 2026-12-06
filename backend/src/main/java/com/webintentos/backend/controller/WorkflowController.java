
package com.webintentos.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.webintentos.backend.entity.User;
import com.webintentos.backend.intent.IntentDetectionService;
import com.webintentos.backend.intent.IntentResponse;
import com.webintentos.backend.permission.Permission;
import com.webintentos.backend.permission.RolePermissionService;
import com.webintentos.backend.service.TaskWorkflowService;
import com.webintentos.backend.service.WorkflowHistoryService;
import com.webintentos.backend.workflow.PendingWorkflowService;
import com.webintentos.backend.workflow.WorkflowExecutionService;

@RestController
@RequestMapping("/api/workflow")
@CrossOrigin(origins = "http://localhost:5173")
public class WorkflowController {

    private final IntentDetectionService intentDetectionService;
    private final WorkflowExecutionService workflowExecutionService;
    private final TaskWorkflowService taskWorkflowService;
    private final PendingWorkflowService pendingWorkflowService;
    private final WorkflowHistoryService historyService;
    private final RolePermissionService rolePermissionService;

    public WorkflowController(
            IntentDetectionService intentDetectionService,
            WorkflowExecutionService workflowExecutionService,
            TaskWorkflowService taskWorkflowService,
            PendingWorkflowService pendingWorkflowService,
            WorkflowHistoryService historyService,
            RolePermissionService rolePermissionService) {

        this.intentDetectionService = intentDetectionService;
        this.workflowExecutionService = workflowExecutionService;
        this.taskWorkflowService = taskWorkflowService;
        this.pendingWorkflowService = pendingWorkflowService;
        this.historyService = historyService;
        this.rolePermissionService = rolePermissionService;
    }

    private User getCurrentUser() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof User user) {
            return user;
        }

        throw new IllegalStateException(
                "Authenticated user not found."
        );
    }

    @PostMapping("/execute")
    public Map<String, Object> executeWorkflow(
            @RequestBody Map<String, String> request) {

        String command = request.get("command");
        String provider = request.get("provider");

        if (command == null || command.isBlank()
                || provider == null || provider.isBlank()) {

            throw new IllegalArgumentException(
                    "Command and AI provider are required."
            );
        }

        IntentResponse detectedIntent = null;

        try {

            detectedIntent =
                    intentDetectionService.detectIntent(command, provider);

            Object result =
                    workflowExecutionService.executeWorkflow(detectedIntent);

            historyService.saveExecution(
                    command,
                    detectedIntent.getIntent(),
                    provider,
                    "SUCCESS"
            );

            return Map.of(
                    "command", command,
                    "detectedIntent", detectedIntent,
                    "executionResult", result
            );

        } catch (RuntimeException exception) {

            historyService.saveExecution(
                    command,
                    detectedIntent == null
                            ? "NOT_DETECTED"
                            : detectedIntent.getIntent(),
                    provider,
                    "FAILED"
            );

            throw exception;
        }
    }

    @PostMapping("/confirm")
    public Map<String, Object> confirmWorkflow(
            @RequestBody Map<String, String> request) {

        User currentUser = getCurrentUser();

        // Check whether the user has permission to create tasks.
        boolean allowed = rolePermissionService.hasPermission(
                currentUser.getRole(),
                Permission.CREATE_TASK
        );

        if (!allowed) {
            throw new SecurityException(
                    "Access denied. You do not have permission to create tasks."
            );
        }

        String token = request.get("confirmationToken");

        // Verify that the token belongs to the logged-in user.
        Map<String, Object> taskDetails =
                pendingWorkflowService.consumeToken(
                        token,
                        currentUser.getId()
                );

        Object createdTask =
                taskWorkflowService.createTaskAfterConfirmation(taskDetails);

        return Map.of(
                "message", "Task created successfully!",
                "createdTask", createdTask
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(
            IllegalArgumentException exception) {

        return Map.of(
                "message",
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleIllegalState(
            IllegalStateException exception) {

        return Map.of(
                "message",
                exception.getMessage()
        );
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, String> handleSecurityException(
            SecurityException exception) {

        return Map.of(
                "message",
                exception.getMessage()
        );
    }
}
