
package com.webintentos.backend.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class WorkflowExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String command;

    private String detectedIntent;

    private String provider;

    private String status;

    private LocalDateTime executedAt;

    @JsonIgnore
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user;

    public WorkflowExecution() {
    }

    public WorkflowExecution(
            String command,
            String detectedIntent,
            String provider,
            String status,
            LocalDateTime executedAt) {

        this.command = command;
        this.detectedIntent = detectedIntent;
        this.provider = provider;
        this.status = status;
        this.executedAt = executedAt;
    }

    public Long getId() {
        return id;
    }

    public String getCommand() {
        return command;
    }

    public String getDetectedIntent() {
        return detectedIntent;
    }

    public String getProvider() {
        return provider;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
