package com.springsecurity.securitydemo.dto;


import lombok.Data;

/**
 * DTO = Data Transfer Object
 * This is what the client sends in the request body when registering.
 * Example JSON: { "username": "john", "password": "john123", "role": "ROLE_USER" }
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String role; // optional — defaults to ROLE_USER if not provided
}

