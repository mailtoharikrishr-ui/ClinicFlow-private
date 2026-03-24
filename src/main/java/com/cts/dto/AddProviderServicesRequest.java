package com.cts.dto;

import java.util.List;

/**
 * DTO for adding multiple provider medical services
 */
public class AddProviderServicesRequest {
    
    private List<ProviderServiceItem> services;
    
    public AddProviderServicesRequest() {}
    
    public AddProviderServicesRequest(List<ProviderServiceItem> services) {
        this.services = services;
    }
    
    public List<ProviderServiceItem> getServices() {
        return services;
    }
    
    public void setServices(List<ProviderServiceItem> services) {
        this.services = services;
    }
    
    /**
     * Inner class representing a single service to add
     */
    public static class ProviderServiceItem {
        private Long serviceId;
        private Integer customDuration;
        private Boolean active;
        
        public ProviderServiceItem() {}
        
        public ProviderServiceItem(Long serviceId, Integer customDuration, Boolean active) {
            this.serviceId = serviceId;
            this.customDuration = customDuration;
            this.active = active;
        }
        
        public Long getServiceId() {
            return serviceId;
        }
        
        public void setServiceId(Long serviceId) {
            this.serviceId = serviceId;
        }
        
        public Integer getCustomDuration() {
            return customDuration;
        }
        
        public void setCustomDuration(Integer customDuration) {
            this.customDuration = customDuration;
        }
        
        public Boolean getActive() {
            return active;
        }
        
        public void setActive(Boolean active) {
            this.active = active;
        }
    }
}
