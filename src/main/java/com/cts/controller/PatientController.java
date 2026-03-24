package com.cts.controller;

import com.cts.entity.Patient;
import com.cts.service.PatientService;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/patients") // Standardized path
@CrossOrigin(origins = "http://localhost:5173") // Crucial for React-Spring connection
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) { 
        this.service = service; 
    }

    // GET: Fetch all patients for the Admin table
    @GetMapping("/patientList")
    public ResponseEntity<List<Patient>> list() { 
        List<Patient> patients = service.getAll();
        return ResponseEntity.ok(patients); 
    }

    // POST: Register/Add a new patient with Validation
    @PostMapping("/addPatient")
    public ResponseEntity<?> create(@Valid @RequestBody Patient p) { 
        // @Valid triggers the rules in Patient.java (Regex, @Past, etc.)
        Patient savedPatient = service.save(p);
        return new ResponseEntity<>(savedPatient, HttpStatus.CREATED);
    }

    // GET: Find a patient by email
    @GetMapping("/email/{email}")
    public ResponseEntity<Patient> getByEmail(@PathVariable String email) {
        Patient patient = service.getByEmail(email);
        return ResponseEntity.ok(patient);
    }

    // GET: Find a specific patient's details
    @GetMapping("/getPatientById/{id}")
    public ResponseEntity<Patient> get(@PathVariable Long id) { 
        Patient patient = service.getById(id);
        return ResponseEntity.ok(patient);
    }

    // DELETE: Remove a patient record
    @DeleteMapping("/deletePatientById/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) { 
        service.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content is standard for delete
    }
}