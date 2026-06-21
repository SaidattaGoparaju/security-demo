package com.springsecurity.securitydemo.dto;

import lombok.Data;

/**
 * What the client sends when logging in.
 * Example JSON: { "username": "john", "password": "john123" }
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
