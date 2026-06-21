package com.springsecurity.securitydemo.filter;

import com.springsecurity.securitydemo.service.CustomUserDetailsService;
import com.springsecurity.securitydemo.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Why it exists: Runs on every single HTTP request before it reaches your controller. It checks for the JWT token in the Authorization header.
// Runs on every request — reads and validates the JWT

/**
 * ═══════════════════════════════════════════════════════
 * WHY THIS FILTER EXISTS — THE GATEKEEPER
 * ═══════════════════════════════════════════════════════
 *
 * Every HTTP request must pass through this filter BEFORE reaching any controller.
 * Think of it like a security guard at the door of a building.
 *
 * FLOW FOR EVERY REQUEST:
 *
 *  Client Request
 *       │
 *       ▼
 *  JwtAuthFilter (this class)
 *       │
 *       ├─► No Authorization header?  → pass through (public endpoints allowed)
 *       │
 *       ├─► Has "Bearer TOKEN"?
 *       │       │
 *       │       ├─► Extract username from token
 *       │       ├─► Load user from DB
 *       │       ├─► Validate token (signature + expiry)
 *       │       └─► Set authentication in SecurityContextHolder
 *       │
 *       ▼
 *  SecurityFilterChain checks URL rules
 *       │
 *       ├─► /api/public/** → allow anyone
 *       ├─► /api/user/**  → need ROLE_USER
 *       ├─► /api/admin/** → need ROLE_ADMIN
 *       │
 *       ▼
 *  Controller method runs
 *
 * SecurityContextHolder = Spring's "who is logged in right now?" storage.
 * It's like a temporary box that holds the current user for this request.
 * ═══════════════════════════════════════════════════════
 */
@Component
@RequiredArgsConstructor
@Slf4j
// Extend OncePerRequestFilter (runs once per request, not multiple times).
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;


    /**
     * Same contract as for {@code doFilter}, but guaranteed to be
     * just invoked once per request within a single request thread.
     * See {@link #shouldNotFilterAsyncDispatch()} for details.
     * <p>Provides HttpServletRequest and HttpServletResponse arguments instead of the
     * default ServletRequest and ServletResponse ones.
     *
     * @param request
     * @param response
     * @param filterChain
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // Step 1: Read the Authorization header
        // Client must send: Authorization: Bearer eyJhbGci...
        final String authHeader = request.getHeader("Authorization");

        // Step 2: If no Bearer token → skip (let SecurityConfig decide if allowed)
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract just the token (remove "Bearer " prefix — 7 chars)
        final String token = authHeader.substring(7);
        String username;

        try{
            username = jwtService.extractUsername(token);
        }
        catch (Exception e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        //Inside doFilterInternal(), follow these steps in order:
        //1. Read header: request.getHeader("Authorization")
        //2. If null or doesn't start with "Bearer " → skip (call filterChain.doFilter and return)
        //3. Extract token: authHeader.substring(7) (removes "Bearer ")
        //4. Extract username from token using JwtService
        //5. If username not null and SecurityContext has no auth yet:
        //  · Load UserDetails from DB
        //  · Validate token
        //  · Create UsernamePasswordAuthenticationToken
        //  · Set it in SecurityContextHolder
        //6. Call filterChain.doFilter(request, response) to continue

        // Step 4: If we got a username AND user not already authenticated
        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null ) {
            // Step 5: Load user from DB
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Step 6: Validate token against the user
            if(jwtService.isTokenValid(token, userDetails)) {

                // Step 7: Create an authentication object
                // null for credentials → token-based, no password needed here
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );

                // Attach request details (IP address etc.)
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Step 8: Tell Spring "this user is authenticated for THIS request"

                SecurityContextHolder.getContext().setAuthentication(authToken);

                log.info("Authenticated user: {} with roles: {}",
                        username, userDetails.getAuthorities());


            }

        }
        // Step 9: Continue to next filter or controller
        filterChain.doFilter(request, response);

    }
}
