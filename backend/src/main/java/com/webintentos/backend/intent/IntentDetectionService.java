
package com.webintentos.backend.intent;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.webintentos.backend.ai.AIProvider;
import com.webintentos.backend.ai.AIService;

import tools.jackson.databind.ObjectMapper;

@Service
public class IntentDetectionService {

    private final AIService aiService;
    private final ObjectMapper objectMapper;

    public IntentDetectionService(
            AIService aiService,
            ObjectMapper objectMapper) {

        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public IntentResponse detectIntent(
            String command,
            String provider) {

        AIProvider selectedProvider;

        try {
            selectedProvider = AIProvider.valueOf(
                    provider.toUpperCase()
            );
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Choose GEMINI, OPENAI, or OLLAMA as the AI provider."
            );
        }

        if (selectedProvider == AIProvider.BOTH) {
            throw new IllegalArgumentException(
                    "Choose one AI provider for intent detection."
            );
        }

        String prompt = """
                You are the AI intent detection engine
                of WebIntentOS.

                Analyze the user's command.

                Supported intents:
                CREATE_TASK
                GET_ALL_TASKS
                GET_PENDING_TASKS
                DELETE_TASK
                UNKNOWN

                Return ONLY valid JSON in this format:

                {
                  "intent": "INTENT_NAME",
                  "description": "Short explanation",
                  "parameters": {},
                  "requiresConfirmation": false
                }

                Rules:
- Use UNKNOWN for unsupported commands.
- Never invent task IDs or task details.
- CREATE_TASK requires confirmation.
- DELETE_TASK requires confirmation.
- For CREATE_TASK, extract title, description and dueDate.
- Use ISO date format YYYY-MM-DD for dueDate.
- If a detail is not provided, use null.
- GET_ALL_TASKS and GET_PENDING_TASKS do not require confirmation.
- Parameters must be a JSON object.
- Do not include Markdown or code fences.

                User command:
                """ + command;

        Map<String, String> result =
                aiService.generateResponse(
                        selectedProvider,
                        prompt
                );

        String aiResponse = result.get(selectedProvider.name());

        try {
            String cleanResponse = aiResponse
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            IntentResponse intentResponse =
                    objectMapper.readValue(
                            cleanResponse,
                            IntentResponse.class
                    );

            if (intentResponse.getParameters() == null) {
                intentResponse.setParameters(Map.of());
            }

            return intentResponse;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to parse AI intent response: "
                            + aiResponse,
                    e
            );
        }
    }
}
