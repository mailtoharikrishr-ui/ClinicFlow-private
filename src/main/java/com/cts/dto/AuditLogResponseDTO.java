package com.cts.dto;
import java.time.LocalDateTime;

public class AuditLogResponseDTO {

    private Long auditID;
    private Long userID;
    private String action;
    private String resource;
    private LocalDateTime timestamp;
    private String details;

    public AuditLogResponseDTO(Long auditID, Long userID, String action,
                                String resource, LocalDateTime timestamp, String details) {
        this.auditID = auditID;
        this.userID = userID;
        this.action = action;
        this.resource = resource;
        this.timestamp = timestamp;
        this.details = details;
    }

    // Getters only

    public Long getAuditID() { return auditID; }
    public Long getUserID() { return userID; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDetails() { return details; }
}
