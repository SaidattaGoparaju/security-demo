package com.springsecurity.securitydemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * These endpoints need NO authentication.
 * Anyone on the internet can call them.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of(
                "message", "Hello! This is PUBLIC. No login needed.",
                "status", "open"
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "app", "Spring Security Demo",
                "version", "1.0",
                "endpoints", Map.of(
                        "public", "/api/public/**",
                        "user", "/api/user/** (needs ROLE_USER or ROLE_ADMIN)",
                        "admin", "/api/admin/** (needs ROLE_ADMIN only)"
                )
        );
    }
}
