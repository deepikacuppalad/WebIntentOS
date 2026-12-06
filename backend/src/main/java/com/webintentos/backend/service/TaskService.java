
package com.webintentos.backend.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.webintentos.backend.entity.Task;
import com.webintentos.backend.entity.User;
import com.webintentos.backend.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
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

    // Create a task for the logged-in user.
    public Task createTask(Task task) {

        User currentUser = getCurrentUser();

        task.setId(null);
        task.setUser(currentUser);

        return taskRepository.save(task);
    }

    // Get only the logged-in user's tasks.
    public List<Task> getAllTasks() {

        User currentUser = getCurrentUser();

        return taskRepository.findByUserId(currentUser.getId());
    }

    // Get only the logged-in user's pending tasks.
    public List<Task> getPendingTasks() {

        User currentUser = getCurrentUser();

        return taskRepository.findByUserIdAndStatus(
                currentUser.getId(),
                "PENDING"
        );
    }

    // Delete only the logged-in user's task.
    public void deleteTask(Long id) {

        User currentUser = getCurrentUser();

        Task task = taskRepository
                .findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Task not found or you do not have permission to delete it."
                        ));

        taskRepository.delete(task);
    }
}
