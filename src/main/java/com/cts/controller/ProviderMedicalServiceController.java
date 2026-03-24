package com.cts.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cts.dto.AddProviderServicesRequest;
import com.cts.entity.MedicalService;
import com.cts.entity.ProviderMedicalService;
import com.cts.repository.MedicalServiceRepository;
import com.cts.service.ProviderMedicalServiceService;

@RestController
@RequestMapping("/provider-services")
public class ProviderMedicalServiceController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProviderMedicalServiceController.class);
    
    @Autowired
    private ProviderMedicalServiceService providerMedicalServiceService;
    
    @Autowired
    private MedicalServiceRepository medicalServiceRepository;
    
    /**
     * Get all active medical services
     */
    @GetMapping("/services")
    public ResponseEntity<List<MedicalService>> getAllActiveServices() {
        try {
            List<MedicalService> services = medicalServiceRepository.findByStatus("ACTIVE");
            return ResponseEntity.ok(services);
        } catch (Exception e) {
            logger.error("Error fetching active services", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get all active services provided by a specific provider
     */
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<?> getProviderServices(@PathVariable Long providerId) {
        try {
            logger.info("Fetching services for provider: {}", providerId);
            List<ProviderMedicalService> services = providerMedicalServiceService.getProviderServices(providerId);
            return ResponseEntity.ok(services);
        } catch (RuntimeException e) {
            logger.error("Error fetching provider services: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    /**
     * Get provider service by ID
     */
    @GetMapping("/{providerServiceId}")
    public ResponseEntity<?> getProviderServiceById(@PathVariable Long providerServiceId) {
        try {
            ProviderMedicalService service = providerMedicalServiceService.getProviderServiceById(providerServiceId);
            if (service == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Service not found");
            }
            return ResponseEntity.ok(service);
        } catch (Exception e) {
            logger.error("Error fetching provider service", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    /**
     * Get all provider services
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllProviderServices() {
        try {
            List<ProviderMedicalService> services = providerMedicalServiceService.getAllProviderServices();
            return ResponseEntity.ok(services);
        } catch (Exception e) {
            logger.error("Error fetching all provider services", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    /**
     * Add multiple medical services to a provider
     */
    @PostMapping("/{providerId}/add-services")
    public ResponseEntity<?> addServicesToProvider(
            @PathVariable Long providerId,
            @RequestBody AddProviderServicesRequest request) {
        try {
            logger.info("Adding services to provider: {}", providerId);
            String result = providerMedicalServiceService.addServicesToProvider(providerId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            logger.error("Error adding services: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error adding services", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while adding services");
        }
    }
}

