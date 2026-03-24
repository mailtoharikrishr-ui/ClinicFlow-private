package com.cts.service;

import java.util.List;

import com.cts.dto.ProviderUpdateRequest;
import com.cts.entity.Provider;

public interface ProviderService  {
    List<Provider> getAllProviders();
    Provider getProviderById(Long id);
    Provider getProviderByUserId(Long userId);
    Provider createProvider(Provider provider);
    Provider updateProvider(Long providerId, ProviderUpdateRequest request);
    void deleteProvider(Long id);
    String cleanupDuplicateProviders();
    void setProviderToInactive(Long userId);
}
