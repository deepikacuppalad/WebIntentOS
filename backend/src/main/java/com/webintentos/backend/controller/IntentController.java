
package com.webintentos.backend.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webintentos.backend.intent.IntentDetectionService;
import com.webintentos.backend.intent.IntentResponse;

@RestController
@RequestMapping("/api/intent")
@CrossOrigin(origins = "http://localhost:5173")
public class IntentController {

    private final IntentDetectionService intentDetectionService;

    public IntentController(
            IntentDetectionService intentDetectionService) {
        this.intentDetectionService = intentDetectionService;
    }

    @PostMapping("/detect")
    public IntentResponse detectIntent(
            @RequestBody IntentRequest request) {

        return intentDetectionService.detectIntent(
                request.getCommand(),
                request.getProvider()
        );
    }

    public static class IntentRequest {

        private String command;
        private String provider;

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
}
