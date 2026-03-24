package com.cts.dto;
import java.time.LocalDateTime;

public class CheckInResponseDTO {

    private Long checkInID;
    private Long appointmentID;
    private LocalDateTime arrivedAt;
    private Integer triageLevel;
    private Long checkedInBy;
    private String status;

    // Constructor for easy mapping from entity
    public CheckInResponseDTO(Long checkInID, Long appointmentID, LocalDateTime arrivedAt,
                               Integer triageLevel, Long checkedInBy, String status) {
        this.checkInID = checkInID;
        this.appointmentID = appointmentID;
        this.arrivedAt = arrivedAt;
        this.triageLevel = triageLevel;
        this.checkedInBy = checkedInBy;
        this.status = status;
    }

    // Getters only — response DTOs don't need setters

    public Long getCheckInID() { return checkInID; }
    public Long getAppointmentID() { return appointmentID; }
    public LocalDateTime getArrivedAt() { return arrivedAt; }
    public Integer getTriageLevel() { return triageLevel; }
    public Long getCheckedInBy() { return checkedInBy; }
    public String getStatus() { return status; }
}