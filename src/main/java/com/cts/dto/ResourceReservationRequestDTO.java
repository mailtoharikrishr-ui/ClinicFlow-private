package com.cts.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class ResourceReservationRequestDTO {

    @NotBlank(message = "Resource type is required")
    @Pattern(regexp = "ROOM|EQUIPMENT",
             message = "Resource type must be either ROOM or EQUIPMENT")
    private String resourceType;

    // Client sends a plain ID — service resolves it to Room or Equipment object
    @NotNull(message = "Resource ID is required")
    private Long resourceID;

    @NotNull(message = "Appointment ID is required")
    private Long appointmentID;

    @NotNull(message = "Start time is required")
    @FutureOrPresent(message = "Start time cannot be in the past")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    private LocalDateTime endTime;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "PENDING|CONFIRMED|CANCELLED",
             message = "Status must be one of: PENDING, CONFIRMED, CANCELLED")
    private String status;

    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public Long getResourceID() { return resourceID; }
    public void setResourceID(Long resourceID) { this.resourceID = resourceID; }

    public Long getAppointmentID() { return appointmentID; }
    public void setAppointmentID(Long appointmentID) { this.appointmentID = appointmentID; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}