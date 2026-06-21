package com.springsecurity.securitydemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * What we send BACK to the client after successful login.
 * The client must save this token and send it with every future request.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;     // The JWT token string
    private String username;
    private String role;
    private String message;
}
