package com.cts.dto;

import java.time.LocalDateTime;

public class ResourceReservationResponseDTO {

    private Long reservationID;
    private String resourceType;
    private Long resourceID;        // extracted from Room or Equipment object
    private Long appointmentID;     // extracted from Appointment object
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public ResourceReservationResponseDTO(Long reservationID, String resourceType,
            Long resourceID, Long appointmentID, LocalDateTime startTime,
            LocalDateTime endTime, String status) {
        this.reservationID = reservationID;
        this.resourceType = resourceType;
        this.resourceID = resourceID;
        this.appointmentID = appointmentID;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    // Getters only
    public Long getReservationID() { return reservationID; }
    public String getResourceType() { return resourceType; }
    public Long getResourceID() { return resourceID; }
    public Long getAppointmentID() { return appointmentID; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }
}