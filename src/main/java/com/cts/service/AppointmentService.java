package com.cts.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
//import java.time.LocalDateTime;

import com.cts.entity.Appointment;
import com.cts.repository.AppointmentRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Appointment createAppointment(Appointment appointment) {
        // Business Logic: The @PrePersist in the Entity handles createdAt and default status.
        // You just need to trigger the save.
        return appointmentRepository.save(appointment);
    }

    public Optional<Appointment> getAppointment(Long id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> getAllAppointment(){
        return appointmentRepository.findAll();
    }
    
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }
    
    public List<Appointment> getAppointmentsByProvider(Long providerId) {
        // This calls the custom query in your repository
        return appointmentRepository.findByProviderId(providerId);
    }

    public List<Appointment> getAppointmentsByStatus(Appointment.Status status) {
        // This utilizes the Enum we added to the entity
        return appointmentRepository.findByStatus(status);
    }

    public Appointment updateAppointment(Appointment appointment) {
        // Optional: Add logic to check if appointment exists before saving
        if (!appointmentRepository.existsById(appointment.getAppointmentId())) {
             throw new RuntimeException("Appointment not found for ID: " + appointment.getAppointmentId());
        }
        return appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }
}