
package com.webintentos.backend.workflow;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.webintentos.backend.entity.User;
import com.webintentos.backend.entity.WorkflowConfiguration;
import com.webintentos.backend.intent.IntentResponse;
import com.webintentos.backend.permission.Permission;
import com.webintentos.backend.permission.RolePermissionService;
import com.webintentos.backend.repository.WorkflowConfigurationRepository;
import com.webintentos.backend.service.TaskService;

@Service
public class WorkflowExecutionService {

    private final TaskService taskService;
    private final PendingWorkflowService pendingWorkflowService;
    private final WorkflowConfigurationRepository workflowConfigurationRepository;
    private final RolePermissionService rolePermissionService;

    public WorkflowExecutionService(
            TaskService taskService,
            PendingWorkflowService pendingWorkflowService,
            WorkflowConfigurationRepository workflowConfigurationRepository,
            RolePermissionService rolePermissionService) {

        this.taskService = taskService;
        this.pendingWorkflowService = pendingWorkflowService;
        this.workflowConfigurationRepository = workflowConfigurationRepository;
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

    private Permission getRequiredPermission(String intent) {

        switch (intent) {

            case "GET_ALL_TASKS":
            case "GET_PENDING_TASKS":
                return Permission.VIEW_TASKS;

            case "CREATE_TASK":
                return Permission.CREATE_TASK;

            case "DELETE_TASK":
                return Permission.DELETE_TASK;

            default:
                return null;
        }
    }

    private void checkPermission(String intent) {

        User currentUser = getCurrentUser();

        Permission requiredPermission =
                getRequiredPermission(intent);

        if (requiredPermission == null) {
            throw new IllegalStateException(
                    "No permission mapping exists for this workflow."
            );
        }

        boolean allowed = rolePermissionService.hasPermission(
                currentUser.getRole(),
                requiredPermission
        );

        if (!allowed) {
            throw new SecurityException(
                    "Access denied. You do not have permission to execute "
                            + intent + "."
            );
        }
    }

    public Object executeWorkflow(IntentResponse intentResponse) {

        String intent = intentResponse.getIntent();

        if ("UNKNOWN".equals(intent)) {
            return Map.of(
                    "message",
                    "Sorry, I could not understand your command."
            );
        }

        // Check the user's permission before executing the workflow.
        checkPermission(intent);

        Optional<WorkflowConfiguration> configuration =
                workflowConfigurationRepository.findByIntent(intent);

        if (configuration.isEmpty()
                || !configuration.get().isEnabled()
                || !"ACTIVE".equals(
                        configuration.get().getImplementationStatus())) {

            throw new IllegalStateException(
                    "This workflow is disabled or not available for execution."
            );
        }

        switch (intent) {

            case "GET_ALL_TASKS":
                return taskService.getAllTasks();

            case "GET_PENDING_TASKS":
                return taskService.getPendingTasks();

            case "CREATE_TASK": {

                User currentUser = getCurrentUser();

String token = pendingWorkflowService.createToken(
        intentResponse.getParameters(),
        currentUser.getId()
);

                return Map.of(
                        "message",
                        "Task creation requires your confirmation.",
                        "confirmationRequired",
                        true,
                        "confirmationToken",
                        token,
                        "taskDetails",
                        intentResponse.getParameters()
                );
            }

            default:
                throw new IllegalStateException(
                        "This workflow is not implemented yet."
                );
        }
    }
}
