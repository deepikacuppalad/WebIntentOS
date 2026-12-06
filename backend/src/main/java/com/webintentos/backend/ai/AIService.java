
package com.webintentos.backend.ai;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final OpenAIService openAIService;
    private final GeminiService geminiService;
    private final OllamaService ollamaService;

    public AIService(
            OpenAIService openAIService,
            GeminiService geminiService,
            OllamaService ollamaService) {

        this.openAIService = openAIService;
        this.geminiService = geminiService;
        this.ollamaService = ollamaService;
    }

    public Map<String, String> generateResponse(
            AIProvider provider, String prompt) {

        Map<String, String> results = new LinkedHashMap<>();

        switch (provider) {

            case OPENAI:
                results.put(
                        "OPENAI",
                        openAIService.generateResponse(prompt)
                );
                break;

            case GEMINI:
                results.put(
                        "GEMINI",
                        geminiService.generateResponse(prompt)
                );
                break;

            case OLLAMA:
                results.put(
                        "OLLAMA",
                        ollamaService.generateResponse(prompt)
                );
                break;

            case BOTH:
                results.put(
                        "OPENAI",
                        openAIService.generateResponse(prompt)
                );

                results.put(
                        "GEMINI",
                        geminiService.generateResponse(prompt)
                );
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported AI provider"
                );
        }

        return results;
    }
}
