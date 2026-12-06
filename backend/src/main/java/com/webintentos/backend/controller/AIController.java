
package com.webintentos.backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webintentos.backend.ai.AIProvider;
import com.webintentos.backend.ai.AIService;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate")
    public Map<String, String> generateResponse(
            @RequestBody AIRequest request) {

        return aiService.generateResponse(
                request.getProvider(),
                request.getPrompt()
        );
    }

    public static class AIRequest {

        private AIProvider provider;
        private String prompt;

        public AIProvider getProvider() {
            return provider;
        }

        public void setProvider(AIProvider provider) {
            this.provider = provider;
        }

        public String getPrompt() {
            return prompt;
        }

        public void setPrompt(String prompt) {
            this.prompt = prompt;
        }
    }
}
