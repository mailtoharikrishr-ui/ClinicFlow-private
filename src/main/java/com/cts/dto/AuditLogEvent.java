package com.cts.dto;
// This is NOT exposed to the client.
// Other services (CheckInService, AppointmentService, etc.)
// use this to trigger audit logging internally.
public class AuditLogEvent {

    private Long userID;
    private String action;
    private String resource;
    private String details;

    public AuditLogEvent(Long userID, String action, String resource, String details) {
        this.userID = userID;
        this.action = action;
        this.resource = resource;
        this.details = details;
    }

    public Long getUserID() { return userID; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public String getDetails() { return details; }
}