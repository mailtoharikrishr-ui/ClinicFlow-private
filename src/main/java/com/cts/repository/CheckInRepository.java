package com.cts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cts.entity.CheckIn;

import java.util.Optional;


@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    
    @Query("SELECT c FROM CheckIn c WHERE c.appointment.appointmentId = :appointmentId")
    Optional<CheckIn> findByAppointmentID(@Param("appointmentId") Long appointmentId);
}
