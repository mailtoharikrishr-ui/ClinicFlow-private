package com.cts.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.dto.ProviderUpdateRequest;
import com.cts.entity.Provider;
import com.cts.service.ProviderService;
import com.cts.service.UserService;

@RestController
@RequestMapping("/providers")
public class ProviderController {
    
    @Autowired
    private ProviderService providerService;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public List<Provider> getAllProviders() {
        return providerService.getAllProviders();
    }

    @PostMapping("/sync")
    public ResponseEntity<String> syncProviders() {
        userService.syncExistingCliniciansToPro();
        return ResponseEntity.ok("Providers synced successfully");
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Provider> getProviderByUserId(@PathVariable Long userId) {
        Provider provider = providerService.getProviderByUserId(userId);
        if (provider == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(provider);
    }
    
    @PutMapping("/{providerId}")
    public ResponseEntity<Provider> updateProvider(
            @PathVariable Long providerId,
            @RequestBody ProviderUpdateRequest request) {
        Provider updatedProvider = providerService.updateProvider(providerId, request);
        return ResponseEntity.ok(updatedProvider);
    }

    @DeleteMapping("/{providerId}")
    public ResponseEntity<String> deleteProvider(@PathVariable Long providerId) {
        providerService.deleteProvider(providerId);
        return ResponseEntity.ok("Provider deleted successfully");
    }
    
    @PostMapping("/cleanup/duplicates")
    public ResponseEntity<String> cleanupDuplicateProviders() {
        String result = providerService.cleanupDuplicateProviders();
        return ResponseEntity.ok(result);
    }
}
