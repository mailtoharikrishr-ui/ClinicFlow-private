package com.cts.service;

import java.util.List;

import com.cts.dto.AddProviderServicesRequest;
import com.cts.entity.ProviderMedicalService;

public interface ProviderMedicalServiceService {
    List<ProviderMedicalService> getAllActiveServices();
    
    List<ProviderMedicalService> getProviderServices(Long providerId);
    
    ProviderMedicalService getProviderServiceById(Long providerServiceId);
    
    List<ProviderMedicalService> getAllProviderServices();
    
    String addServicesToProvider(Long providerId, AddProviderServicesRequest request);
}
