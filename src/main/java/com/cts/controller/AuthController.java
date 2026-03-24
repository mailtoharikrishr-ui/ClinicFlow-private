package com.cts.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.cts.dto.RegisterRequest;
import com.cts.entity.User;
import com.cts.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    
    @Autowired
    private UserService userService;

@PostMapping("/register")
public ResponseEntity<User> registerUser(@Valid @RequestBody RegisterRequest request) {
    // This uses your existing 'register' method in the service
    User registeredUser = userService.register(request);
    return ResponseEntity.status(201).body(registeredUser);
}
}
