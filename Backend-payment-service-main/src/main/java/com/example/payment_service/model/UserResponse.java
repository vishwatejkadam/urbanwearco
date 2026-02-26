package com.example.payment_service.model;


public class UserResponse {
    private String email;

    public UserResponse() {
    }

    public UserResponse(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

