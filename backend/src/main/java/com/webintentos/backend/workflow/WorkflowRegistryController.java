
package com.webintentos.backend.workflow;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflows")
@CrossOrigin(origins = "http://localhost:5173")
public class WorkflowRegistryController {

    private final WorkflowRegistryService workflowRegistryService;

    public WorkflowRegistryController(
            WorkflowRegistryService workflowRegistryService) {

        this.workflowRegistryService = workflowRegistryService;
    }

    @GetMapping
    public List<WorkflowInfo> getAllWorkflows() {

        return workflowRegistryService.getAllWorkflows();
    }
}
