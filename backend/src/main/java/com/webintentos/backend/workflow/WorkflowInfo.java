
package com.webintentos.backend.workflow;

public class WorkflowInfo {

    private String name;
    private String description;
    private String intent;
    private String status;

    public WorkflowInfo(
            String name,
            String description,
            String intent,
            String status) {

        this.name = name;
        this.description = description;
        this.intent = intent;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIntent() {
        return intent;
    }

    public String getStatus() {
        return status;
    }
}
