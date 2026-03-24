package com.cts.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;


@Entity
@Table(name = "services")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MedicalService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long serviceId;

    @NotBlank(message = "Service name is required")
    @Column(nullable = false)
    private String name;

    @Min(value = 5, message = "Duration must be at least 5 minutes")
    @Column(nullable = false)
    private int durationMinutes;

    @Min(value = 0, message = "Preparation time cannot be negative")
    @Column(nullable = false)
    private int preparationTime;

    private String category;

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACTIVE|INACTIVE", message = "Status must be ACTIVE or INACTIVE")
    @Column(nullable = false)
    private String status = "ACTIVE";

    // One service has exactly one booking rule
    // mappedBy = "service" means BookingRule owns the FK column (service_id)
    @OneToOne(mappedBy = "service", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BookingRule bookingRule;

    // Constructors
    public MedicalService() {}

    public MedicalService(String name, int durationMinutes, int preparationTime, String category) {
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.preparationTime = preparationTime;
        this.category = category;
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getPreparationTime() { return preparationTime; }
    public void setPreparationTime(int preparationTime) { this.preparationTime = preparationTime; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }


    public BookingRule getBookingRule() { return bookingRule; }
    public void setBookingRule(BookingRule bookingRule) { this.bookingRule = bookingRule; }
}