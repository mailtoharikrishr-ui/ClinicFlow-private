package com.cts.service;

import com.cts.dto.ResourceReservationRequestDTO;
import com.cts.dto.ResourceReservationResponseDTO;
import com.cts.entity.Appointment;
import com.cts.entity.Equipment;
import com.cts.entity.ResourceReservation;
import com.cts.entity.Room;
import com.cts.repository.AppointmentRepository;
import com.cts.repository.EquipmentRepository;
import com.cts.repository.ResourceReservationRepository;
import com.cts.repository.RoomRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResourceReservationService {

    private final ResourceReservationRepository reservationRepository;
    private final AppointmentRepository appointmentRepository;
    private final RoomRepository roomRepository;
    private final EquipmentRepository equipmentRepository;

    public ResourceReservationService(ResourceReservationRepository reservationRepository,
                                      AppointmentRepository appointmentRepository,
                                      RoomRepository roomRepository,
                                      EquipmentRepository equipmentRepository) {
        this.reservationRepository = reservationRepository;
        this.appointmentRepository = appointmentRepository;
        this.roomRepository = roomRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional
    public ResponseEntity<?> createReservation(ResourceReservationRequestDTO requestDTO) {

        // Validate: endTime must be after startTime
        if (!requestDTO.getEndTime().isAfter(requestDTO.getStartTime())) {
            return ResponseEntity.badRequest()
                .body("End time must be after start time");
        }

        // Conflict check using fixed repository query
        List<ResourceReservation> conflicts = reservationRepository.findConflictingReservations(
            requestDTO.getResourceType(),
            requestDTO.getResourceID(),
            requestDTO.getStartTime(),
            requestDTO.getEndTime()
        );

        if (!conflicts.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Resource is already reserved for the requested time slot");
        }

        // Look up Appointment object
        Appointment appointment = appointmentRepository
            .findById(requestDTO.getAppointmentID())
            .orElseThrow(() -> new RuntimeException(
                "Appointment not found with ID: " + requestDTO.getAppointmentID()));

        // Map DTO → Entity
        ResourceReservation reservation = new ResourceReservation();
        reservation.setResourceType(requestDTO.getResourceType());
        reservation.setAppointment(appointment);       // was: setAppointmentID(Long)
        reservation.setStartTime(requestDTO.getStartTime());
        reservation.setEndTime(requestDTO.getEndTime());
        reservation.setStatus(requestDTO.getStatus());

        // Resolve Room or Equipment based on resourceType
        if ("ROOM".equals(requestDTO.getResourceType())) {
            Room room = roomRepository
                .findById(requestDTO.getResourceID())
                .orElseThrow(() -> new RuntimeException(
                    "Room not found with ID: " + requestDTO.getResourceID()));
            reservation.setRoom(room);                 // was: setResourceID(Long)

        } else if ("EQUIPMENT".equals(requestDTO.getResourceType())) {
            Equipment equipment = equipmentRepository
                .findById(requestDTO.getResourceID())
                .orElseThrow(() -> new RuntimeException(
                    "Equipment not found with ID: " + requestDTO.getResourceID()));
            reservation.setEquipment(equipment);       // was: setResourceID(Long)
        }

        // Persist
        ResourceReservation saved = reservationRepository.save(reservation);

        // Extract IDs back from object references for the response
        Long savedResourceID = "ROOM".equals(saved.getResourceType())
            ? saved.getRoom().getRoomId()
            : saved.getEquipment().getEquipmentID();

        ResourceReservationResponseDTO response = new ResourceReservationResponseDTO(
            saved.getReservationID(),
            saved.getResourceType(),
            savedResourceID,                                       // was: saved.getResourceID()
            saved.getAppointment().getAppointmentId(),             // was: saved.getAppointmentID()
            saved.getStartTime(),
            saved.getEndTime(),
            saved.getStatus()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public ResponseEntity<?> getReservationsByAppointment(Long appointmentID) {
        // Fixed: use corrected repository method name
        List<ResourceReservation> reservations =
            reservationRepository.findByAppointment_AppointmentId(appointmentID);

        if (reservations.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("No reservations found for appointment ID: " + appointmentID);
        }

        List<ResourceReservationResponseDTO> response = reservations.stream()
            .map(r -> {
                Long resourceID = "ROOM".equals(r.getResourceType())
                    ? r.getRoom().getRoomId()
                    : r.getEquipment().getEquipmentID();

                return new ResourceReservationResponseDTO(
                    r.getReservationID(), r.getResourceType(), resourceID,
                    r.getAppointment().getAppointmentId(),          // was: r.getAppointmentID()
                    r.getStartTime(), r.getEndTime(), r.getStatus()
                );
            }).toList();

        return ResponseEntity.ok(response);
    }
}