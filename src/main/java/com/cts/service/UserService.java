package com.cts.service;

import java.util.List;

import com.cts.entity.User;

import com.cts.dto.RegisterRequest;
import com.cts.entity.Patient;


public interface UserService {
    User register(RegisterRequest request);
    List<User> getPendingUsers();
    User approveUser(Long id);
    User rejectUser(Long id); 
    User login(String email, String password); 
    User createUser(User user);
    List<User> getAllUsers();
    List<Patient> getAllPatients();
    void toggleStatus(Long id);
    void syncExistingCliniciansToPro();
}