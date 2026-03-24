package com.cts.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.cts.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs on application startup to synchronize existing ACTIVE clinicians
 * to the Provider table if they don't already have a Provider record.
 * 
 * This ensures backward compatibility with existing clinicians who were
 * created before the Provider table was introduced.
 */
@Component
public class ProviderSyncOnStartup implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(ProviderSyncOnStartup.class);
    
    @Autowired
    private UserService userService;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("================================================");
        logger.info("Starting Provider sync for existing clinicians");
        logger.info("================================================");
        
        try {
            userService.syncExistingCliniciansToPro();
            
            logger.info("================================================");
            logger.info("Provider sync completed successfully");
            logger.info("================================================");
        } catch (Exception e) {
            logger.error("Error during Provider sync on startup", e);
            // Don't fail startup if sync fails - log and continue
        }
    }
}
