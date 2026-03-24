package com.cts.dto;
import jakarta.validation.constraints.*;

public class CheckInRequestDTO {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentID;

    @NotNull(message = "Triage level is required")
    @Min(value = 1, message = "Triage level must be at least 1")
    @Max(value = 5, message = "Triage level must be at most 5")
    private Integer triageLevel;

    @NotNull(message = "Checked-in-by staff ID is required")
    private Long checkedInBy;

    @NotBlank(message = "Status is required")
    @Pattern(
        regexp = "WAITING|IN_PROGRESS|COMPLETED|CANCELLED",
        message = "Status must be one of: WAITING, IN_PROGRESS, COMPLETED, CANCELLED"
    )
    private String status;

    // Getters and Setters

    public Long getAppointmentID() { return appointmentID; }
    public void setAppointmentID(Long appointmentID) { this.appointmentID = appointmentID; }

    public Integer getTriageLevel() { return triageLevel; }
    public void setTriageLevel(Integer triageLevel) { this.triageLevel = triageLevel; }

    public Long getCheckedInBy() { return checkedInBy; }
    public void setCheckedInBy(Long checkedInBy) { this.checkedInBy = checkedInBy; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}