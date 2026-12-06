
package com.webintentos.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.webintentos.backend.entity.User;
import com.webintentos.backend.entity.WorkflowExecution;
import com.webintentos.backend.repository.WorkflowExecutionRepository;

@Service
public class WorkflowHistoryService {

    private final WorkflowExecutionRepository repository;

    public WorkflowHistoryService(
            WorkflowExecutionRepository repository) {
        this.repository = repository;
    }

    // Get the currently authenticated user.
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

    // Save execution under the logged-in user's account.
    public void saveExecution(
            String command,
            String detectedIntent,
            String provider,
            String status) {

        User currentUser = getCurrentUser();

        WorkflowExecution execution = new WorkflowExecution(
                command,
                detectedIntent,
                provider,
                status,
                LocalDateTime.now()
        );

        execution.setUser(currentUser);

        repository.save(execution);
    }

    // Retrieve only the logged-in user's history.
    public List<WorkflowExecution> getAllExecutions() {

        User currentUser = getCurrentUser();

        return repository.findByUserIdOrderByExecutedAtDesc(
                currentUser.getId()
        );
    }
}
