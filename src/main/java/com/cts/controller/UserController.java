package com.cts.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

import com.cts.dto.LoginResponse;
import com.cts.entity.User;
import com.cts.service.UserService;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:5173") // Ensures React can connect
public class UserController {

    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        try {
            // 1. Extract credentials
            String email = loginRequest.getEmail();
            String password = loginRequest.getPassword();
            
            // 2. Call service (Service handles password check and status check)
            User user = userService.login(email, password);
            
            // 3. Determine custom welcome message based on Role
            String welcomeMessage = "";
            switch (user.getRole()) {
                case PATIENT:
                    welcomeMessage = "Welcome to Patient Portal";
                    break;
                case CLINICIAN:
                    welcomeMessage = "Welcome to Clinician Dashboard";
                    break;
                case CLINIC_MANAGER:
                    welcomeMessage = "Welcome to Manager Dashboard";
                    break;
                case FRONT_DESK:
                    welcomeMessage = "Welcome to Front Desk Portal";
                    break;
                case ADMIN:
                    welcomeMessage = "Welcome to Admin Panel";
                    break;
                default:
                    welcomeMessage = "Login successful!";
            }
            
            // 4. Build the LoginResponse using your DTO
            LoginResponse response = new LoginResponse(
                user.getUserId(),
                user.getEmail(),
                user.getName(),
                user.getRole().toString(),
                welcomeMessage
            );
            
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            // 5. Return the specific error message (e.g., "Invalid credentials" or "Account Pending")
            // Sending it as a plain string so React's error.response.data can read it directly
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred");
        }
    }
    
    @GetMapping("/debug/all")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
}