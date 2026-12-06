
package com.webintentos.backend.ai;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;

@Service
public class OllamaService {

    private final RestClient restClient = RestClient.builder()
            .baseUrl("http://localhost:11434")
            .build();

    public String generateResponse(String prompt) {

        JsonNode response = restClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", "llama3.2:3b",
                        "prompt", prompt,
                        "stream", false
                ))
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            throw new RuntimeException(
                    "Empty response from Ollama");
        }

        String result = response.path("response").stringValue();

        if (result.isBlank()) {
            throw new RuntimeException(
                    "No text response received from Ollama");
        }

        return result;
    }
}
