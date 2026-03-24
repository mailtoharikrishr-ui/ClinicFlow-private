package com.cts.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;

@Entity
@Table(name = "provider")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Provider {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long providerId;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 50)
    private String name;
    
    @Column(nullable = true, length = 100)
    private String specialty;
    
    @Column(nullable = true, length = 100)
    private String qualifications;
    
    @Column(name = "default_session_length", nullable = true)
    private Integer defaultSessionLength;
    
    @Column(nullable = false, length = 50)
    private String status;

    // Getters and Setters
    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }

    public Integer getDefaultSessionLength() { return defaultSessionLength; }
    public void setDefaultSessionLength(Integer defaultSessionLength) { this.defaultSessionLength = defaultSessionLength; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}