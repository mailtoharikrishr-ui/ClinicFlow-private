package com.cts.entity;
import java.util.List;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "rooms")
@Data
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomId;

    @NotBlank(message = "Room name is required")
    @Size(max = 20, message = "Name must not exceed 20 characters")
    private String name;

    @NotBlank(message = "Room type is required") // e.g., Consultation, ICU, General
    @Pattern(regexp = "CONSULTATION|ICU|GENERAL|WAITING|LAB", message = "Type must be CONSULTATION, ICU, GENERAL, WAITING, or LAB")
    private String type;

    @NotBlank(message = "Location is required") // e.g., Floor 1, Wing B
    private String location;

    @NotBlank(message = "Status is required") // e.g., Available, Occupied, Maintenance
    @Pattern(regexp = "AVAILABLE|OCCUPIED|MAINTENANCE", message = "Status must be AVAILABLE, OCCUPIED, or MAINTENANCE")
    private String status = "AVAILABLE";

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Appointment> appointments;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ResourceReservation> reservations;
}
