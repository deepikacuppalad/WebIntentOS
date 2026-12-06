
package com.webintentos.backend.service;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.webintentos.backend.entity.Task;

@Service
public class TaskWorkflowService {

    private final TaskService taskService;

    public TaskWorkflowService(TaskService taskService) {
        this.taskService = taskService;
    }

    public Task createTaskAfterConfirmation(
            Map<String, Object> parameters) {

        String title = (String) parameters.get("title");

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Task title is required."
            );
        }

        String description =
                (String) parameters.get("description");

        Object dueDateValue = parameters.get("dueDate");

        LocalDate dueDate = null;

        if (dueDateValue != null
                && !dueDateValue.toString().isBlank()) {
            try {
                dueDate = LocalDate.parse(
                        dueDateValue.toString()
                );
            } catch (Exception e) {
                throw new IllegalArgumentException(
                        "Due date must use YYYY-MM-DD format."
                );
            }
        }

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setStatus("PENDING");

        return taskService.createTask(task);
    }
}
