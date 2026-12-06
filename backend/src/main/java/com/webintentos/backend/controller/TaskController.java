
package com.webintentos.backend.controller;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webintentos.backend.entity.Task;
import com.webintentos.backend.entity.User;
import com.webintentos.backend.permission.Permission;
import com.webintentos.backend.permission.RolePermissionService;
import com.webintentos.backend.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:5173")
public class TaskController {

    private final TaskService taskService;
    private final RolePermissionService rolePermissionService;

    public TaskController(
            TaskService taskService,
            RolePermissionService rolePermissionService) {
        this.taskService = taskService;
        this.rolePermissionService = rolePermissionService;
    }

    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        if (principal instanceof User user) {
            return user;
        }

        throw new IllegalStateException("Authenticated user not found.");
    }

    private void checkPermission(Permission permission) {
        User user = getCurrentUser();

        if (!rolePermissionService.hasPermission(user.getRole(), permission)) {
            throw new SecurityException(
                    "Access denied. You do not have permission: " + permission);
        }
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {
        checkPermission(Permission.CREATE_TASK);
        task.setId(null);
        task.setUser(null);
        return taskService.createTask(task);
    }

    @GetMapping
    public List<Task> getAllTasks() {
        checkPermission(Permission.VIEW_TASKS);
        return taskService.getAllTasks();
    }

    @GetMapping("/pending")
    public List<Task> getPendingTasks() {
        checkPermission(Permission.VIEW_TASKS);
        return taskService.getPendingTasks();
    }

    @DeleteMapping("/{id}")
    public String deleteTask(@PathVariable Long id) {
        checkPermission(Permission.DELETE_TASK);
        taskService.deleteTask(id);
        return "Task deleted successfully";
    }
}
