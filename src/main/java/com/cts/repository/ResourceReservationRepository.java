package com.cts.repository;

import com.cts.entity.ResourceReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface ResourceReservationRepository
        extends JpaRepository<ResourceReservation, Long> {

    // Fixed: traverse object reference appointment.appointmentId instead of plain field
    List<ResourceReservation> findByAppointment_AppointmentId(Long appointmentId);

    // Fixed: query uses room.roomId or equipment.equipmentID depending on resourceType
    @Query("""
        SELECT r FROM ResourceReservation r
        WHERE r.status IN ('PENDING', 'CONFIRMED')
          AND r.startTime < :endTime
          AND r.endTime   > :startTime
          AND (
            (r.resourceType = 'ROOM'      AND r.room.roomId      = :resourceID) OR
            (r.resourceType = 'EQUIPMENT' AND r.equipment.equipmentID = :resourceID)
          )
    """)
    List<ResourceReservation> findConflictingReservations(
            @Param("resourceType") String resourceType,
            @Param("resourceId") Long resourceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
