
package com.webintentos.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webintentos.backend.entity.WorkflowExecution;
import com.webintentos.backend.service.WorkflowHistoryService;

@RestController
@RequestMapping("/api/workflow-history")
@CrossOrigin(origins = "http://localhost:5173")
public class WorkflowHistoryController {

    private final WorkflowHistoryService historyService;

    public WorkflowHistoryController(
            WorkflowHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<WorkflowExecution> getAllHistory() {
        return historyService.getAllExecutions();
    }
}
