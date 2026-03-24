package com.cts.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cts.dto.AddProviderServicesRequest;
import com.cts.entity.MedicalService;
import com.cts.entity.Provider;
import com.cts.entity.ProviderMedicalService;
import com.cts.repository.MedicalServiceRepository;
import com.cts.repository.ProviderMedicalServiceRepository;
import com.cts.repository.ProviderRepository;

@Service
public class ProviderMedicalServiceServiceImpl implements ProviderMedicalServiceService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProviderMedicalServiceServiceImpl.class);
    
    @Autowired
    private ProviderMedicalServiceRepository providerServiceRepository;
    
    @Autowired
    private MedicalServiceRepository medicalServiceRepository;
    
    @Autowired
    private ProviderRepository providerRepository;
    
    @Override
    public List<ProviderMedicalService> getAllActiveServices() {
        return providerServiceRepository.findAll();
    }
    
    @Override
    public List<ProviderMedicalService> getProviderServices(Long providerId) {
        logger.info("Fetching active services for provider: {}", providerId);
        
        // Verify provider exists
        if (!providerRepository.existsById(providerId)) {
            throw new RuntimeException("Provider not found");
        }
        
        List<ProviderMedicalService> services = providerServiceRepository.findByProviderProviderIdAndActiveTrue(providerId);
        logger.info("Found {} active services for provider {}", services.size(), providerId);
        return services;
    }
    
    @Override
    public ProviderMedicalService getProviderServiceById(Long providerServiceId) {
        return providerServiceRepository.findById(providerServiceId).orElse(null);
    }
    
    @Override
    public List<ProviderMedicalService> getAllProviderServices() {
        return providerServiceRepository.findAll();
    }
    
    @Override
    public String addServicesToProvider(Long providerId, AddProviderServicesRequest request) {
        logger.info("Adding services to provider: {}", providerId);
        
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Provider not found: " + providerId));
        
        int count = 0;
        for (AddProviderServicesRequest.ProviderServiceItem item : request.getServices()) {
            MedicalService service = medicalServiceRepository.findById(item.getServiceId())
                    .orElseThrow(() -> new RuntimeException("Service not found: " + item.getServiceId()));
            
            ProviderMedicalService providerService = new ProviderMedicalService(
                provider,
                service,
                item.getCustomDuration()
            );
            
            if (item.getActive() != null) {
                providerService.setActive(item.getActive());
            }
            
            providerServiceRepository.save(providerService);
            count++;
            logger.debug("Added service {} to provider {}", item.getServiceId(), providerId);
        }
        
        String message = String.format("Successfully added %d service(s) to provider", count);
        logger.info(message);
        return message;
    }
}

