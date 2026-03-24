package com.cts.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Patient findByEmail(String email);
}

