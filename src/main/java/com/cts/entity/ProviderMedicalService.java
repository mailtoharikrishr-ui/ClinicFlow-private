package com.cts.entity;

import org.hibernate.annotations.OnDelete;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Added this import
import jakarta.persistence.*;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "provider_services")
// THIS IS THE ONLY LINE YOU NEEDED TO ADD TO FIX THE BYTEBUDDY ERROR
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 
public class ProviderMedicalService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long providerServiceId;

    // Kept your original field name so the Repository works
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Provider provider;

    // Kept your original field name
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MedicalService service;

    @Column(name = "custom_duration")
    private Integer customDuration;

    @Column(name = "provider_name", length = 100)
    private String providerName;

    @Column(name = "service_name", length = 100)
    private String serviceName;

    @Column(name = "active")
    private Boolean active = true;
  
    public ProviderMedicalService() {
    }

    public ProviderMedicalService(Provider providerId, MedicalService serviceId, Integer customDuration) {
        this.provider = providerId;
        this.service = serviceId;
        this.customDuration = customDuration;
        this.providerName = providerId != null ? providerId.getName() : null;
        this.serviceName = serviceId != null ? serviceId.getName() : null;
        this.active = true;
    }

    public Long getProviderServiceId() {
        return providerServiceId;
    }
    
    public void setProviderServiceId(Long providerServiceId) {
        this.providerServiceId = providerServiceId;
    }

    public Provider getProvider_id() {
        return provider;
    }

    public void setProvider_id(Provider provider_id) {
        this.provider = provider_id;
    }

    public MedicalService getService_id() {
        return service;
    }

    public void setService_id(MedicalService service_id) {
        this.service = service_id;
    }

    public Integer getCustomDuration() {
        return customDuration;
    }   

    public void setCustomDuration(Integer customDuration) {
        this.customDuration = customDuration;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}