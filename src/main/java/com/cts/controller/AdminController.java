package com.cts.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.entity.User;
import com.cts.service.UserService;

@RestController
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;

    @GetMapping("/pending")
    public List<User> getPendingUsers() {
        return userService.getPendingUsers();
    }

    @PutMapping("/approve/{id}")
    public User approveUser(@PathVariable Long id) {
        return userService.approveUser(id);
    }
    
    @PutMapping("/reject/{id}")
    public User rejectUser(@PathVariable Long id) {
        return userService.rejectUser(id);
    }

    @GetMapping("/users/all")
    public List<User> getAllUsers()
    {
        return userService.getAllUsers();
    }

    @PutMapping("/toggle-status/{id}")
    public ResponseEntity<String> toggleUserStatus(@PathVariable Long id)
    {
        userService.toggleStatus(id);
        return ResponseEntity.ok("Status updated Successfully");
    }
}
