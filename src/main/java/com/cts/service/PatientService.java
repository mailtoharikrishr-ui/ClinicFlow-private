package com.cts.service;

import com.cts.entity.Patient;
import com.cts.repository.PatientRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientService {
    private final PatientRepository repo;

    public PatientService(PatientRepository repo) { 
        this.repo = repo; 
    }

    public List<Patient> getAll() { 
        return repo.findAll(); 
    }
    
    public Patient save(Patient patient) { 
        return repo.save(patient); 
    }

    public Patient getById(Long id) { 
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Patient not found")); 
    }

    public Patient getByEmail(String email) {
        Patient patient = repo.findByEmail(email);
        if (patient == null) {
            throw new RuntimeException("Patient not found for email: " + email);
        }
        return patient;
    }

    public void delete(Long id) { 
        repo.deleteById(id); 
    }
}