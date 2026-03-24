package com.cts.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Entity
@Data
public class BookingRule {

    @Id
    private Long id = 1L;

    @Min(value = 0, message = "Min lead time cannot be negative")
    private int minLeadTimeHours = 24;

    @Min(value = 1, message = "Max advance booking days must be at least 1")
    private int maxAdvanceBookingDays = 30;

    @Min(value = 0, message = "Cancellation window cannot be negative")
    private int cancellationWindowHours = 12;

    // One BookingRule belongs to exactly one Service
    // @JoinColumn here means booking_rule table holds the service_id FK column
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false, unique = true)
    private MedicalService service;
}