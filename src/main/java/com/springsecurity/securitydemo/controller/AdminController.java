package com.springsecurity.securitydemo.controller;

import com.springsecurity.securitydemo.entity.AppUser;
import com.springsecurity.securitydemo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * AUTHORIZATION EXAMPLE: ADMIN-only endpoints.
 *
 * @PreAuthorize("hasRole('ADMIN')")  → uses Spring Expression Language (SpEL)
 * @Secured("ROLE_ADMIN")             → simpler, no SpEL support
 *
 * DIFFERENCE:
 *   @PreAuthorize can do complex logic:
 *     @PreAuthorize("hasRole('ADMIN') and #username == authentication.name")
 *   @Secured can only do simple role checks.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> dashboard(Authentication auth) {
        return Map.of(
                "message", "Welcome ADMIN! You have full control.",
                "username", auth.getName(),
                "access", "ADMIN level - highest privilege"
        );
    }

    @GetMapping("/users")
    @Secured("ROLE_ADMIN")   // alternative to @PreAuthorize for simple role checks
    public List<AppUser> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> stats() {
        long count = userService.getAllUsers().size();
        return Map.of(
                "totalUsers", count,
                "serverTime", System.currentTimeMillis()
        );
    }
}
