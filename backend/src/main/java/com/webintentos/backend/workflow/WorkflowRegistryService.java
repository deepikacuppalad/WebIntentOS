
package com.webintentos.backend.workflow;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class WorkflowRegistryService {

    public List<WorkflowInfo> getAllWorkflows() {

        return List.of(

            new WorkflowInfo(
                "Create Task",
                "Create a new task with title, description and due date.",
                "CREATE_TASK",
                "ACTIVE"
            ),

            new WorkflowInfo(
                "Get All Tasks",
                "Retrieve all tasks stored in the database.",
                "GET_ALL_TASKS",
                "ACTIVE"
            ),

            new WorkflowInfo(
                "Get Pending Tasks",
                "Display tasks that are still pending.",
                "GET_PENDING_TASKS",
                "ACTIVE"
            ),

            new WorkflowInfo(
                "Delete Task",
                "Delete a task using its task ID. Execution is not yet implemented.",
                "DELETE_TASK",
                "PLANNED"
            )

        );
    }
}
