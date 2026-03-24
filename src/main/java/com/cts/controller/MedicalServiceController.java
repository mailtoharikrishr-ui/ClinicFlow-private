package com.cts.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.entity.MedicalService;
import com.cts.repository.MedicalServiceRepository;

@RestController
@RequestMapping("/admin/services")
@CrossOrigin(origins = "http://localhost:3000")
public class MedicalServiceController {

    @Autowired
    private MedicalServiceRepository serviceRepository;

    @GetMapping("/all")
    public List<MedicalService> getAllServices() {
        return serviceRepository.findAll();
    }

    @GetMapping("/{id}")
    public MedicalService getServiceById(@PathVariable Long id) {
        MedicalService service = serviceRepository.findById(id).orElse(null);
        if (service == null) {
            return null;
        }
        return service;
    }

    @PostMapping("/add")
    public MedicalService addService(@RequestBody MedicalService medicalService) {
        return serviceRepository.save(medicalService);
    }

    @PutMapping("/toggle/{id}")
    public ResponseEntity<String> toggleServiceStatus(@PathVariable Long id) {
        MedicalService service = serviceRepository.findById(id).orElseThrow();
        service.setStatus(service.getStatus().equals("ACTIVE") ? "INACTIVE" : "ACTIVE");
        serviceRepository.save(service);
        return ResponseEntity.ok("Service status updated");
    }

   
@PutMapping("/update/{id}")
public ResponseEntity<MedicalService> updateService(@PathVariable Long id, @RequestBody MedicalService serviceDetails) {
    MedicalService service = serviceRepository.findById(id).orElseThrow();
    
    service.setName(serviceDetails.getName());
    service.setCategory(serviceDetails.getCategory());
    service.setDurationMinutes(serviceDetails.getDurationMinutes());
    service.setPreparationTime(serviceDetails.getPreparationTime());
    
    MedicalService updatedService = serviceRepository.save(service);
    return ResponseEntity.ok(updatedService);
}


@DeleteMapping("/delete/{id}")
public ResponseEntity<String> deleteService(@PathVariable Long id) {
    serviceRepository.deleteById(id);
    return ResponseEntity.ok("Service deleted successfully");
}

}
