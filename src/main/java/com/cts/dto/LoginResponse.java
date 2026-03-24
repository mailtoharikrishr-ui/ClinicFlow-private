package com.cts.dto;

/**
 * DTO for login response containing user info and role
 */
public class LoginResponse {
    private Long userId;
    private String email;
    private String name;
    private String role;
    private String message;
    
    public LoginResponse() {}
    
    public LoginResponse(Long userId, String email, String name, String role, String message) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
        this.message = message;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
