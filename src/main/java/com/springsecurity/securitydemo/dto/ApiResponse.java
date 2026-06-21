package com.springsecurity.securitydemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Generic API response wrapper.
 * Used for consistent success/error messages everywhere.
 */
@Data
@AllArgsConstructor
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data; // can hold any extra data

    public static ApiResponse ok(String message) {
        return new ApiResponse(true, message, null);
    }

    public static ApiResponse ok(String message, Object data) {
        return new ApiResponse(true, message, data);
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(false, message, null);
    }
}
