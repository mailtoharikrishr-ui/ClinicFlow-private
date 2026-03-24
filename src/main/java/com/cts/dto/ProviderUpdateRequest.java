package com.cts.dto;

/**
 * DTO for updating Provider information
 * Allows updating specialty, qualifications, and default session length
 */
public class ProviderUpdateRequest {
    
    private String specialty;
    private String qualifications;
    private Integer defaultSessionLength;
    
    public ProviderUpdateRequest() {}
    
    public ProviderUpdateRequest(String specialty, String qualifications, Integer defaultSessionLength) {
        this.specialty = specialty;
        this.qualifications = qualifications;
        this.defaultSessionLength = defaultSessionLength;
    }
    
    public String getSpecialty() {
        return specialty;
    }
    
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
    
    public String getQualifications() {
        return qualifications;
    }
    
    public void setQualifications(String qualifications) {
        this.qualifications = qualifications;
    }
    
    public Integer getDefaultSessionLength() {
        return defaultSessionLength;
    }
    
    public void setDefaultSessionLength(Integer defaultSessionLength) {
        this.defaultSessionLength = defaultSessionLength;
    }
}
