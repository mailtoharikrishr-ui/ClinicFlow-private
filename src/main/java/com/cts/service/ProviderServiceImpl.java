package com.cts.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;

import com.cts.dto.ProviderUpdateRequest;
import com.cts.entity.Provider;
import com.cts.exception.ResourceNotFoundException;
import com.cts.repository.ProviderRepository;

@Service
public class ProviderServiceImpl implements ProviderService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProviderServiceImpl.class);
    
    @Autowired
    private ProviderRepository providerRepository;

    @Override
    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    @Override
    public Provider getProviderById(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", id));
    }

    @Override
    public Provider getProviderByUserId(Long userId) {
        try {
            Provider provider = providerRepository.findByUserId(userId);
            if (provider != null) {
                logger.debug("Retrieved Provider for userId: {}, specialty: {}, qualifications: {}",
                    userId, provider.getSpecialty(), provider.getQualifications());
            } else {
                logger.warn("No Provider record found for userId: {}", userId);
            }
            return provider;
        } catch (IncorrectResultSizeDataAccessException e) {
            // If there are duplicates, get the first one and clean up others
            logger.warn("Multiple Provider records found for userId: {}, retrieving the first one", userId);
            Provider provider = providerRepository.findFirstByUserId(userId);
            if (provider != null) {
                logger.debug("Retrieved first Provider for userId: {}", userId);
                cleanupDuplicateProviders(userId, provider.getProviderId());
            }
            return provider;
        }
    }

    @Override
    public Provider createProvider(Provider provider) {
        logger.debug("Creating new Provider for userId: {}, name: {}", provider.getUserId(), provider.getName());
        return providerRepository.save(provider);
    }

    @Override
    public Provider updateProvider(Long providerId, ProviderUpdateRequest request) {
        Provider provider = getProviderById(providerId);
        
        if (request.getSpecialty() != null && !request.getSpecialty().isEmpty()) {
            provider.setSpecialty(request.getSpecialty());
        }
        if (request.getQualifications() != null && !request.getQualifications().isEmpty()) {
            provider.setQualifications(request.getQualifications());
        }
        if (request.getDefaultSessionLength() != null) {
            provider.setDefaultSessionLength(request.getDefaultSessionLength());
        }
        
        Provider updatedProvider = providerRepository.save(provider);
        logger.info("Provider updated: providerId={}, specialty={}, qualifications={}, sessionLength={}", 
            providerId, provider.getSpecialty(), provider.getQualifications(), provider.getDefaultSessionLength());
        
        return updatedProvider;
    }

    @Override
    public void setProviderToInactive(Long userId) {
        Provider provider = providerRepository.findByUserId(userId);
        if (provider != null) {
            provider.setStatus("INACTIVE");
            providerRepository.save(provider);
            logger.info("Provider set to INACTIVE: providerId={}, userId={}", 
                provider.getProviderId(), userId);
        } else {
            logger.warn("No Provider record found to set inactive for userId: {}", userId);
        }
    }

    @Override
    public void deleteProvider(Long id) {
        Provider provider = getProviderById(id);
        providerRepository.delete(provider);
        logger.info("Provider deleted: providerId={}, userId={}", id, provider.getUserId());
    }

    @Override
    public String cleanupDuplicateProviders() {
        List<Provider> allProviders = providerRepository.findAll();
        int deletedCount = 0;
        
        // Group providers by userId to find duplicates
        Map<Long, List<Provider>> providersByUserId = new HashMap<>();
        for (Provider provider : allProviders) {
            providersByUserId.computeIfAbsent(provider.getUserId(), k -> new ArrayList<>()).add(provider);
        }
        
        // Delete duplicates, keeping only the first one for each user
        for (List<Provider> userProviders : providersByUserId.values()) {
            if (userProviders.size() > 1) {
                // Sort by providerId to keep the first one
                userProviders.sort((p1, p2) -> p1.getProviderId().compareTo(p2.getProviderId()));
                
                // Delete all except the first
                for (int i = 1; i < userProviders.size(); i++) {
                    Provider duplicate = userProviders.get(i);
                    providerRepository.delete(duplicate);
                    deletedCount++;
                    logger.info("Deleted duplicate Provider: providerId={}, userId={}", 
                        duplicate.getProviderId(), duplicate.getUserId());
                }
            }
        }
        
        logger.info("Cleanup completed. Deleted {} duplicate Provider records", deletedCount);
        return String.format("Cleanup completed. Deleted %d duplicate Provider records", deletedCount);
    }
    
    private void cleanupDuplicateProviders(Long userId, Long keepProviderId) {
        List<Provider> allUserProviders = providerRepository.findAllByUserId(userId);
        for (Provider provider : allUserProviders) {
            if (!provider.getProviderId().equals(keepProviderId)) {
                providerRepository.delete(provider);
                logger.info("Deleted duplicate Provider: providerId={}, userId={}", 
                    provider.getProviderId(), userId);
            }
        }
    }
}
