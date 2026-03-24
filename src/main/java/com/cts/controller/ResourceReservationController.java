package com.cts.controller;

import com.cts.dto.ResourceReservationRequestDTO;
import com.cts.service.ResourceReservationService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ResourceReservationController {

    private final ResourceReservationService reservationService;

    public ResourceReservationController(ResourceReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // Create a new resource reservation
    @PostMapping("/add")
    public ResponseEntity<?> createReservation(
            @Valid @RequestBody ResourceReservationRequestDTO requestDTO) {
        return reservationService.createReservation(requestDTO);
    }

    // Get all reservations for a given appointment
    @GetMapping("/appointment/{appointmentID}")
    public ResponseEntity<?> getByAppointment(@PathVariable Long appointmentID) {
        return reservationService.getReservationsByAppointment(appointmentID);
    }
}