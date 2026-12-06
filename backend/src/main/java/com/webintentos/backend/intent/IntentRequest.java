
package com.webintentos.backend.intent;

public class IntentRequest {

    private String command;
    private String provider;

    public IntentRequest() {
    }

    public IntentRequest(String command, String provider) {
        this.command = command;
        this.provider = provider;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}
