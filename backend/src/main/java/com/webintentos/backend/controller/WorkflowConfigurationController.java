
package com.webintentos.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.webintentos.backend.entity.WorkflowConfiguration;
import com.webintentos.backend.service.WorkflowConfigurationService;

@RestController
@RequestMapping("/api/workflow-configurations")
@CrossOrigin(origins = "http://localhost:5173")
public class WorkflowConfigurationController {

    private final WorkflowConfigurationService service;

    public WorkflowConfigurationController(
            WorkflowConfigurationService service) {
        this.service = service;
    }

    @GetMapping
    public List<WorkflowConfiguration> getAllWorkflows() {
        return service.getAllWorkflows();
    }

    @PatchMapping("/{intent}")
    public WorkflowConfiguration updateWorkflowStatus(
            @PathVariable String intent,
            @RequestBody Map<String, Boolean> request) {

        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Enabled status is required."
            );
        }

        try {
            return service.updateWorkflowStatus(intent, enabled);

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
            );

        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                exception.getMessage()
            );
        }
    }
}
