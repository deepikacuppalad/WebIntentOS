
package com.webintentos.backend.service;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.webintentos.backend.entity.WorkflowConfiguration;
import com.webintentos.backend.repository.WorkflowConfigurationRepository;

@Service
public class WorkflowConfigurationService implements CommandLineRunner {

    private final WorkflowConfigurationRepository repository;

    public WorkflowConfigurationService(
            WorkflowConfigurationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        addWorkflow(
            "Create Task",
            "Create a new task with title, description and due date.",
            "CREATE_TASK",
            true,
            "ACTIVE"
        );

        addWorkflow(
            "Get All Tasks",
            "Retrieve all tasks stored in the database.",
            "GET_ALL_TASKS",
            true,
            "ACTIVE"
        );

        addWorkflow(
            "Get Pending Tasks",
            "Display tasks that are still pending.",
            "GET_PENDING_TASKS",
            true,
            "ACTIVE"
        );

        addWorkflow(
            "Delete Task",
            "Delete a task using its task ID.",
            "DELETE_TASK",
            false,
            "PLANNED"
        );
    }

    private void addWorkflow(
            String name,
            String description,
            String intent,
            boolean enabled,
            String implementationStatus) {

        if (repository.findByIntent(intent).isEmpty()) {
            WorkflowConfiguration workflow =
                new WorkflowConfiguration(
                    name,
                    description,
                    intent,
                    enabled,
                    implementationStatus
                );

            repository.save(workflow);
        }
    }

    public List<WorkflowConfiguration> getAllWorkflows() {
        return repository.findAll();
    }

    @Transactional
    public WorkflowConfiguration updateWorkflowStatus(
            String intent,
            boolean enabled) {

        WorkflowConfiguration workflow = repository.findByIntent(intent)
            .orElseThrow(() ->
                new IllegalArgumentException("Workflow not found: " + intent)
            );

        if (enabled && !"ACTIVE".equals(workflow.getImplementationStatus())) {
            throw new IllegalStateException(
                "This workflow is not implemented yet."
            );
        }

        workflow.setEnabled(enabled);

        return repository.save(workflow);
    }
}
