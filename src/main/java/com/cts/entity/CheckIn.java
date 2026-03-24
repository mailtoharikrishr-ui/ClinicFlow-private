package com.cts.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "check_in")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long checkInID;

    @NotNull(message = "Arrival time is required")
    @PastOrPresent(message = "Arrival time cannot be in the future")
    private LocalDateTime arrivedAt;

    @NotNull(message = "Triage level is required")
    @Min(value = 1, message = "Triage level must be at least 1")
    @Max(value = 5, message = "Triage level must be at most 5")
    private Integer triageLevel;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "WAITING|IN_PROGRESS|COMPLETED|CANCELLED",
             message = "Invalid status")
    private String status;

    // Fixed: was plain Long checkedInBy, now proper FK to User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_in_by", nullable = false)
    private User checkedInBy;

    // Fixed: now object reference instead of plain Long
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    // Getters and Setters
    public Long getCheckInID() { return checkInID; }
    public void setCheckInID(Long checkInID) { this.checkInID = checkInID; }
    public LocalDateTime getArrivedAt() { return arrivedAt; }
    public void setArrivedAt(LocalDateTime arrivedAt) { this.arrivedAt = arrivedAt; }
    public Integer getTriageLevel() { return triageLevel; }
    public void setTriageLevel(Integer triageLevel) { this.triageLevel = triageLevel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public User getCheckedInBy() { return checkedInBy; }
    public void setCheckedInBy(User checkedInBy) { this.checkedInBy = checkedInBy; }
    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }
}
