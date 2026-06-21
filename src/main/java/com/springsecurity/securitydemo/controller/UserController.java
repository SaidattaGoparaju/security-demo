package com.springsecurity.securitydemo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * AUTHORIZATION EXAMPLE: USER endpoints.
 *
 * Two layers of protection:
 * 1. URL level: SecurityConfig says /api/user/** needs ROLE_USER or ROLE_ADMIN
 * 2. Method level: @PreAuthorize on each method (extra fine-grained control)
 *
 * WHY BOTH? URL-level is broader. Method-level is more specific.
 * Best practice is URL-level for groups, method-level for special cases.
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Map<String, String> dashboard(Authentication auth) {
        // Authentication object = who is currently logged in (from SecurityContext)
        return Map.of(
                "message", "Welcome to USER Dashboard!",
                "username", auth.getName(),
                "roles", auth.getAuthorities().toString(),
                "access", "USER level"
        );
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Map<String, Object> profile(Authentication auth) {
        return Map.of(
                "username", auth.getName(),
                "authorities", auth.getAuthorities().toString(),
                "authenticated", auth.isAuthenticated()
        );
    }

    @GetMapping("/my-data")
    @PreAuthorize("isAuthenticated()")   // any logged-in user
    public Map<String, String> myData(Authentication auth) {
        return Map.of(
                "data", "Private data for: " + auth.getName(),
                "note", "Only logged-in users can see this"
        );
    }
}
