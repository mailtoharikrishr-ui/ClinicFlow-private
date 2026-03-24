package com.cts.controller;

import com.cts.service.AuditLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auditlogs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // No POST endpoint — audit logs are created internally by services only

    // Get all logs for a specific user
    @GetMapping("/user/{userID}")
    public ResponseEntity<?> getByUser(@PathVariable Long userID) {
        return auditLogService.getLogsByUser(userID);
    }

    // Get all logs for a specific resource type
    @GetMapping("/resource/{resource}")
    public ResponseEntity<?> getByResource(@PathVariable String resource) {
        return auditLogService.getLogsByResource(resource);
    }

    // Get logs within a time range
    // Example: GET /api/auditlogs/range?from=2025-01-01T00:00:00&to=2025-01-31T23:59:59
    @GetMapping("/range")
    public ResponseEntity<?> getByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return auditLogService.getLogsByTimeRange(from, to);
    }
}