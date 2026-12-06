
package com.webintentos.backend.intent;

import java.util.Map;

public class IntentResponse {

    private String intent;
    private String description;
    private Map<String, Object> parameters;
    private boolean requiresConfirmation;

    public IntentResponse() {
    }

    public IntentResponse(
            String intent,
            String description,
            Map<String, Object> parameters,
            boolean requiresConfirmation) {

        this.intent = intent;
        this.description = description;
        this.parameters = parameters;
        this.requiresConfirmation = requiresConfirmation;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public boolean isRequiresConfirmation() {
        return requiresConfirmation;
    }

    public void setRequiresConfirmation(boolean requiresConfirmation) {
        this.requiresConfirmation = requiresConfirmation;
    }
}
