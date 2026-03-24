package com.cts.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditID;

    @NotNull(message = "User ID is required")
    private Long userID;

    @NotBlank(message = "Action is required")
    private String action;         // e.g. "CREATE", "UPDATE", "DELETE", "LOGIN"

    @NotBlank(message = "Resource is required")
    private String resource;       // e.g. "Appointment", "CheckIn", "ResourceReservation"

    @NotNull(message = "Timestamp is required")
    private LocalDateTime timestamp;
    @Column(columnDefinition = "TEXT")
    private String details;        // Optional: JSON or plain text with extra context

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    // Getters only — no setters to enforce immutability at the object level

    public Long getAuditID() { return auditID; }
    public Long getUserID() { return userID; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDetails() { return details; }

    // Package-private constructor for the builder only
    AuditLog() {}

    // Static builder — the only way to construct an AuditLog
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AuditLog log = new AuditLog();

        public Builder userID(Long userID) { log.userID = userID; return this; }
        public Builder action(String action) { log.action = action; return this; }
        public Builder resource(String resource) { log.resource = resource; return this; }
        public Builder timestamp(LocalDateTime timestamp) { log.timestamp = timestamp; return this; }
        public Builder details(String details) { log.details = details; return this; }

        public AuditLog build() { return log; }
    }
}
