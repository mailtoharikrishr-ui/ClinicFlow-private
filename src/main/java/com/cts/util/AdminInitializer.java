package com.cts.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.cts.entity.User;
import com.cts.enums.Role;
import com.cts.enums.Status;
import com.cts.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
       
        if (userRepository.findByEmail("admin@clinicflow.com") == null) {
            User admin = new User();
            admin.setName("System Admin");
            admin.setEmail("admin@clinicflow.com");
            admin.setPassword("admin123");
            admin.setPhone("9999999999");
            admin.setRole(Role.ADMIN);
            admin.setStatus(Status.ACTIVE);
            
            userRepository.save(admin);
            System.out.println("-----------------------------------------");
            System.out.println("DEFAULT ADMIN CREATED:");
            System.out.println("Email: admin@clinicflow.com");
            System.out.println("Pass: admin123");
            System.out.println("-----------------------------------------");
        }
    }
}