package com.cts.service;

import java.util.List;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.cts.dto.RegisterRequest;
import com.cts.entity.Patient;
import com.cts.entity.Provider;
import com.cts.entity.User;
import com.cts.enums.Role;
import com.cts.enums.Status;
import com.cts.exception.DuplicateResourceException;
import com.cts.exception.ResourceNotFoundException;
import com.cts.exception.UnauthorizedException;
import com.cts.repository.PatientRepository;
import com.cts.repository.ProviderRepository;
import com.cts.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private ProviderRepository providerRepository;
    
    @Autowired
    private ProviderService providerService;
    
    @Autowired
    private PatientRepository patientRepository;

@Override
public User register(RegisterRequest request) {
    // 1. Check for duplicate email
    if (userRepository.findByEmail(request.getEmail()) != null) {
        throw new DuplicateResourceException("User", "email", request.getEmail());
    }

    User user = new User();
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setPassword(request.getPassword());
    user.setPhone(request.getPhone());

    // 2. Handle Role and Status logic
    Role role;
    try {
        role = Role.valueOf(request.getRole().toUpperCase());
    } catch (Exception e) {
        role = Role.PATIENT;
    }
    user.setRole(role);

    // Patients are ACTIVE immediately; Staff/Admin are PENDING
    if (role == Role.PATIENT) {
        user.setStatus(Status.ACTIVE);
    } else {
        user.setStatus(Status.PENDING);
    }

    User savedUser = userRepository.save(user);
    
    // 3. If patient, also create a Patient record
    if (role == Role.PATIENT) {
        Patient patient = new Patient();
        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setPassword(request.getPassword());
        patient.setPhone(request.getPhone());
        patient.setGender(request.getGender() != null ? request.getGender() : "Male");
        patient.setPrimaryContact(request.getPrimaryContact() != null ? request.getPrimaryContact() : "Not specified");
        
        // Parse DOB if provided
        if (request.getDob() != null && !request.getDob().isEmpty()) {
            try {
                patient.setDob(LocalDate.parse(request.getDob()));
            } catch (Exception e) {
                logger.warn("Failed to parse DOB: " + request.getDob());
            }
        }
        
        patient.setStatus("Active");
        patientRepository.save(patient);
    }
    
    return savedUser;
}


    @Override
    public List<User> getPendingUsers() {
        return userRepository.findByStatus(Status.PENDING);
    }

    @Override
    public User approveUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(Status.ACTIVE);
        User approvedUser = userRepository.save(user);
        
        // Add to Provider database if role is CLINICIAN or CLINIC_MANAGER
        if (user.getRole() == Role.CLINICIAN || user.getRole() == Role.CLINIC_MANAGER) {
            // Check if Provider already exists (idempotent)
            Provider existingProvider = providerRepository.findByUserId(user.getUserId());
            
            if (existingProvider == null) {
                // Create new Provider record only if it doesn't exist
                Provider provider = new Provider();
                provider.setUserId(user.getUserId());
                provider.setName(user.getName());
                provider.setStatus("ACTIVE");
                providerRepository.save(provider);
                logger.info("Provider record created for approved user: userId={}, name={}, role={}", 
                    user.getUserId(), user.getName(), user.getRole());
            } else {
                // Update existing Provider status to ACTIVE
                existingProvider.setStatus("ACTIVE");
                providerRepository.save(existingProvider);
                logger.info("Provider record updated for re-approved user: userId={}, name={}, role={}", 
                    user.getUserId(), user.getName(), user.getRole());
            }
        }
        
        return approvedUser;
    }

    @Override
    public User rejectUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(Status.REJECTED);

        if(user.getRole() == Role.CLINICIAN || user.getRole() == Role.CLINIC_MANAGER) {
            providerService.setProviderToInactive(user.getUserId());
            logger.info("Provider set to inactive for rejected clinician: userId={}", user.getUserId());
        }

        logger.info("User rejected: userId={}, email={}", user.getUserId(), user.getEmail());
        return userRepository.save(user);
    }

    @Override
    public User createUser(User user) {
        return userRepository.save(user);
    }

@Override
    public User login(String email, String password) {
        // 1. Find user by email
        User user = userRepository.findByEmail(email);
        
        // 2. Validate credentials
        if (user == null || !user.getPassword().equals(password)) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        // 3. ENFORCE STATUS: Only 'ACTIVE' users can enter the system
        // This prevents PENDING or REJECTED clinicians from logging in
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus().toString())) {
            String statusMsg = user.getStatus().toString().toLowerCase();
            throw new UnauthorizedException(
                "Your account is currently " + statusMsg + ". Please wait for administrator approval."
            );
        }

        return user;
    }

    @Override
    public List<Patient> getAllPatients()
    {
        return patientRepository.findAll();
    }

    
    @Override
    public List<User> getAllUsers()
    {
        return userRepository.findByRoleNot(Role.PATIENT);
    }
@Override
public void toggleStatus(Long id) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Logic: If they are currently ACTIVE, we de-activate them.
    // If they are INACTIVE (or anything else), we activate them.
    if (user.getStatus() == Status.ACTIVE) {
        user.setStatus(Status.INACTIVE);
    } else {
        user.setStatus(Status.ACTIVE);
    }
    userRepository.save(user);
}
    

    @Override
    public void syncExistingCliniciansToPro() {
        logger.info("Starting Provider sync for existing ACTIVE CLINICIAN/CLINIC_MANAGER users");
        
        // Get all ACTIVE users with CLINICIAN or CLINIC_MANAGER roles
        List<User> users = userRepository.findAll();
        int createdCount = 0;
        int skippedCount = 0;
        
        for (User user : users) {
            if (user.getStatus() == Status.ACTIVE && 
                (user.getRole() == Role.CLINICIAN || user.getRole() == Role.CLINIC_MANAGER)) {
                
                // Check if provider already exists
                Provider existingProvider = providerRepository.findByUserId(user.getUserId());
                
                if (existingProvider == null) {
                    Provider provider = new Provider();
                    provider.setUserId(user.getUserId());
                    provider.setName(user.getName());
                    provider.setStatus("ACTIVE");
                    providerRepository.save(provider);
                    createdCount++;
                    logger.debug("Created Provider record for userId: {}, name: {}, role: {}", 
                        user.getUserId(), user.getName(), user.getRole());
                } else {
                    skippedCount++;
                    logger.debug("Provider already exists for userId: {}, skipping", user.getUserId());
                }
            }
        }
        
        logger.info("Provider sync completed. Created: {}, Skipped: {}", createdCount, skippedCount);
    }
}