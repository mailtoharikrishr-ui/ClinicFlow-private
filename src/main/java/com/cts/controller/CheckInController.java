package com.cts.controller;

import com.cts.dto.CheckInRequestDTO;
import com.cts.dto.CheckInResponseDTO;
import com.cts.service.CheckInService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/addCheckin")
    public ResponseEntity<CheckInResponseDTO> checkInPatient(
            @Valid @RequestBody CheckInRequestDTO requestDTO) {

        return checkInService.processPatientCheckIn(requestDTO);
    }
}