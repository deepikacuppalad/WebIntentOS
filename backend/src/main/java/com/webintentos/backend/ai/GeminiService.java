
package com.webintentos.backend.ai;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://generativelanguage.googleapis.com/v1beta")
            .build();

    public String generateResponse(String prompt) {

        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {

                JsonNode response = restClient.post()
                        .uri("/models/gemini-3.8-flash:generateContent")
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of(
                                "contents", List.of(
                                        Map.of(
                                                "parts", List.of(
                                                        Map.of("text", prompt)
                                                )
                                        )
                                )
                        ))
                        .retrieve()
                        .body(JsonNode.class);

                if (response == null) {
                    throw new RuntimeException(
                            "Empty response from Gemini");
                }

                String result = response.path("candidates")
                        .path(0)
                        .path("content")
                        .path("parts")
                        .path(0)
                        .path("text")
                        .stringValue();

                if (result.isBlank()) {
                    throw new RuntimeException(
                            "No text response received from Gemini");
                }

                return result;

            } catch (HttpServerErrorException.ServiceUnavailable e) {

                System.out.println(
                        "Gemini unavailable. Attempt "
                                + attempt + " of " + maxAttempts
                );

                if (attempt == maxAttempts) {
                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Gemini is temporarily unavailable. Please try again later."
                    );
                }

                try {
                    Thread.sleep(attempt * 2000L);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();

                    throw new RuntimeException(
                            "Gemini retry interrupted",
                            interruptedException
                    );
                }
            }
        }

        throw new RuntimeException("Gemini request failed");
    }
}
