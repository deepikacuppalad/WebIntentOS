
package com.webintentos.backend.workflow;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class PendingWorkflowService {

    private static final long TOKEN_EXPIRY_MINUTES = 10;

    private final Map<String, PendingWorkflow> pendingWorkflows =
            new ConcurrentHashMap<>();

    public String createToken(
            Map<String, Object> taskDetails,
            Long userId) {

        if (userId == null) {
            throw new IllegalStateException(
                    "Authenticated user is required."
            );
        }

        String token = UUID.randomUUID().toString();

        Instant expiryTime =
                Instant.now().plusSeconds(TOKEN_EXPIRY_MINUTES * 60);

        PendingWorkflow workflow = new PendingWorkflow(
                new HashMap<>(taskDetails),
                userId,
                expiryTime
        );

        pendingWorkflows.put(token, workflow);

        return token;
    }

    public Map<String, Object> consumeToken(
            String token,
            Long userId) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Confirmation token is required."
            );
        }

        if (userId == null) {
            throw new IllegalStateException(
                    "Authenticated user is required."
            );
        }

        PendingWorkflow workflow = pendingWorkflows.get(token);

        if (workflow == null) {
            throw new IllegalArgumentException(
                    "Confirmation token is invalid or has already been used."
            );
        }

        if (!workflow.userId.equals(userId)) {
            throw new SecurityException(
                    "Access denied. This confirmation token belongs to another user."
            );
        }

        if (Instant.now().isAfter(workflow.expiryTime)) {
            pendingWorkflows.remove(token, workflow);

            throw new IllegalArgumentException(
                    "Confirmation token has expired. Please execute the command again."
            );
        }

        if (!pendingWorkflows.remove(token, workflow)) {
            throw new IllegalArgumentException(
                    "Confirmation token has already been used."
            );
        }

        return new HashMap<>(workflow.taskDetails);
    }

    @Scheduled(fixedRate = 60000)
    public void cleanExpiredTokens() {

        Instant now = Instant.now();

        pendingWorkflows.entrySet().removeIf(
                entry -> now.isAfter(entry.getValue().expiryTime)
        );

        System.out.println("Expired confirmation tokens cleaned up.");
    }

    private static class PendingWorkflow {

        private final Map<String, Object> taskDetails;
        private final Long userId;
        private final Instant expiryTime;

        private PendingWorkflow(
                Map<String, Object> taskDetails,
                Long userId,
                Instant expiryTime) {

            this.taskDetails = taskDetails;
            this.userId = userId;
            this.expiryTime = expiryTime;
        }
    }
}
