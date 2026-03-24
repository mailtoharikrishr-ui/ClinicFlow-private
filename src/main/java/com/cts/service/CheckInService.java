package com.cts.service;

import com.cts.dto.CheckInRequestDTO;
import com.cts.dto.CheckInResponseDTO;
import com.cts.entity.Appointment;
import com.cts.entity.CheckIn;
import com.cts.entity.User;
import com.cts.repository.AppointmentRepository;
import com.cts.repository.CheckInRepository;
import com.cts.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CheckInService {

    private final CheckInRepository checkinRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public CheckInService(CheckInRepository checkinRepository,
                          AppointmentRepository appointmentRepository,
                          UserRepository userRepository) {
        this.checkinRepository = checkinRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ResponseEntity<CheckInResponseDTO> processPatientCheckIn(CheckInRequestDTO requestDTO) {

        // Look up Appointment object by ID — entity now needs object reference not plain Long
        Appointment appointment = appointmentRepository
            .findById(requestDTO.getAppointmentID())
            .orElseThrow(() -> new RuntimeException(
                "Appointment not found with ID: " + requestDTO.getAppointmentID()));

        // Look up User object by ID — checkedInBy is now a User FK not a plain Long
        User checkedInBy = userRepository
            .findById(requestDTO.getCheckedInBy())
            .orElseThrow(() -> new RuntimeException(
                "User not found with ID: " + requestDTO.getCheckedInBy()));

        // Map DTO → Entity using object references
        CheckIn checkIn = new CheckIn();
        checkIn.setAppointment(appointment);       // was: setAppointmentID(Long)
        checkIn.setCheckedInBy(checkedInBy);       // was: setCheckedInBy(Long)
        checkIn.setTriageLevel(requestDTO.getTriageLevel());
        checkIn.setStatus(requestDTO.getStatus());
        checkIn.setArrivedAt(LocalDateTime.now());

        // Persist
        CheckIn saved = checkinRepository.save(checkIn);

        // Map Entity → Response DTO
        // Extract IDs back out from object references for the response
        CheckInResponseDTO response = new CheckInResponseDTO(
            saved.getCheckInID(),
            saved.getAppointment().getAppointmentId(),   // was: saved.getAppointmentID()
            saved.getArrivedAt(),
            saved.getTriageLevel(),
            saved.getCheckedInBy().getUserId(),          // was: saved.getCheckedInBy()
            saved.getStatus()
        );

        return ResponseEntity.ok(response);
    }
}