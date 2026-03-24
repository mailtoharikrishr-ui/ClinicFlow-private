package com.cts.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;


import java.time.LocalDate;
import java.util.List;

@Entity
@Data 
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Patient name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    // --- SPLIT CONTACT FIELDS ---
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address (e.g., patient@gmail.com)")
    @Column(unique = true) // Prevents duplicate registrations
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be exactly 10 digits")
    private String phone;
    // ----------------------------

    @NotBlank(message = "Primary emergency contact is required")
    @Size(max = 50, message = "Primary contact name must not exceed 50 characters")
    private String primaryContact;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dob;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(
        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$", 
        message = "Password must contain one uppercase, one lowercase, one number, and one special character"
    )
    private String password;
    
    private String status = "Active";

}