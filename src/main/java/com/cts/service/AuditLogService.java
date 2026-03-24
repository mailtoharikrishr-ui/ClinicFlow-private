package com.cts.service;

import com.cts.dto.AuditLogEvent;
import com.cts.dto.AuditLogResponseDTO;
import com.cts.entity.AuditLog;
import com.cts.repository.AuditLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Called internally by other services — not exposed via REST directly
    @Transactional
    public void log(AuditLogEvent event) {
        AuditLog entry = AuditLog.builder()
            .userID(event.getUserID())
            .action(event.getAction())
            .resource(event.getResource())
            .timestamp(LocalDateTime.now())
            .details(event.getDetails())
            .build();

        auditLogRepository.save(entry);
    }

    // Admin: get all logs for a user
    public ResponseEntity<?> getLogsByUser(Long userID) {
        List<AuditLog> logs = auditLogRepository.findByUserID(userID);
        if (logs.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("No audit logs found for user ID: " + userID);
        }
        return ResponseEntity.ok(toResponseList(logs));
    }

    // Admin: get all logs for a resource type
    public ResponseEntity<?> getLogsByResource(String resource) {
        List<AuditLog> logs = auditLogRepository.findByResource(resource);
        if (logs.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("No audit logs found for resource: " + resource);
        }
        return ResponseEntity.ok(toResponseList(logs));
    }

    // Admin: get logs within a time range
    public ResponseEntity<?> getLogsByTimeRange(LocalDateTime from, LocalDateTime to) {
        if (to.isBefore(from)) {
            return ResponseEntity.badRequest()
                .body("'to' timestamp must be after 'from' timestamp");
        }
        List<AuditLog> logs = auditLogRepository.findByTimestampBetween(from, to);
        if (logs.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("No audit logs found in the given time range");
        }
        return ResponseEntity.ok(toResponseList(logs));
    }

    // Helper: map list of entities to response DTOs
    private List<AuditLogResponseDTO> toResponseList(List<AuditLog> logs) {
        return logs.stream()
            .map(l -> new AuditLogResponseDTO(
                l.getAuditID(), l.getUserID(), l.getAction(),
                l.getResource(), l.getTimestamp(), l.getDetails()
            )).toList();
    }
}
