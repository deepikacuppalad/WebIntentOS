
package com.webintentos.backend.ai;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;

@Service
public class OpenAIService {

    @Value("${openai.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.openai.com/v1")
            .build();

    public String generateResponse(String prompt) {

        JsonNode response = restClient.post()
                .uri("/responses")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", "gpt-4.1-mini",
                        "input", prompt
                ))
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            throw new RuntimeException("Empty response from OpenAI");
        }

        for (JsonNode output : response.path("output")) {
            for (JsonNode content : output.path("content")) {

                if ("output_text".equals(
                        content.path("type").stringValue())) {

                    return content.path("text").stringValue();
                }
            }
        }

        throw new RuntimeException(
                "No text response received from OpenAI");
    }
}
