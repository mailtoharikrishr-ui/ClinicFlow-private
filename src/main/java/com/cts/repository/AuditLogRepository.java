package com.cts.repository;

import com.cts.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // All actions performed by a specific user
    List<AuditLog> findByUserID(Long userID);

    // All audit entries for a specific resource type (e.g. "Appointment")
    List<AuditLog> findByResource(String resource);

    // All actions of a specific type (e.g. "DELETE")
    List<AuditLog> findByAction(String action);

    // Audit trail within a time range — useful for compliance reports
    List<AuditLog> findByTimestampBetween(LocalDateTime from, LocalDateTime to);

    // Combined: what did this user do on this resource?
    List<AuditLog> findByUserIDAndResource(Long userID, String resource);
}
