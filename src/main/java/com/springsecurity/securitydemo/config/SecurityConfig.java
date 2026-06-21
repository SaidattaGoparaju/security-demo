package com.springsecurity.securitydemo.config;

//Why it exists: Defines ALL security rules. Tells Spring who can access what URL, how to verify passwords, and what filters to run.
//Annotate with: @Configuration, @EnableWebSecurity, @EnableMethodSecurity

//Write 4 @Bean methods:
//
//securityFilterChain — the main rules:
//· .cors(...) — allow React app
//· .csrf disabled
//· .authorizeHttpRequests — permitAll for /api/auth/**, /api/public/**; hasRole for others
//· sessionManagement → STATELESS
//· addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
//
//passwordEncoder → return new BCryptPasswordEncoder()
//
//authenticationProvider → DaoAuthenticationProvider, set userDetailsService + passwordEncoder
//
//authenticationManager → return config.getAuthenticationManager()


import com.springsecurity.securitydemo.filter.JwtAuthFilter;
import com.springsecurity.securitydemo.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * ═══════════════════════════════════════════════════════
 * THE MAIN SECURITY BRAIN
 * ═══════════════════════════════════════════════════════
 * <p>
 * This class answers 3 big questions:
 * <p>
 * 1. WHO CAN ACCESS WHAT? (Authorization rules per URL)
 * 2. HOW DO WE VERIFY IDENTITY? (Authentication mechanism)
 * 3. WHAT EXTRA SECURITY FEATURES? (CSRF, CORS, Sessions)
 * <p>
 * AUTHENTICATION vs AUTHORIZATION (most important interview question):
 * <p>
 * AUTHENTICATION = "Who are you?"
 * → Verify username + password, check JWT token
 * → Answer: "You are John"
 * <p>
 * AUTHORIZATION = "What can you do?"
 * → Check roles and permissions
 * → Answer: "John is a USER, he cannot access /api/admin"
 * <p>
 * BEANS CREATED HERE:
 * 1. SecurityFilterChain  → The main rules
 * 2. PasswordEncoder      → BCrypt for password hashing
 * 3. AuthenticationProvider → Connects UserDetailsService + PasswordEncoder
 * 4. AuthenticationManager  → Used to trigger login authentication
 * 5. CorsConfigurationSource → Allow React app to call our API
 * ═══════════════════════════════════════════════════════
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    /**
     * BEAN 1: SecurityFilterChain
     * This is the HEART of Spring Security configuration.
     * It defines ALL the rules for every HTTP request.
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ── CORS: Allow our React app (localhost:5173) to call this API ────
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // ── CSRF: Disabled for REST API + JWT ────────────────────────────
                // WHY DISABLE CSRF?
                // CSRF attacks exploit browser cookies (session-based apps).
                // We use JWT in headers — browsers don't auto-send headers.
                // So CSRF is not a threat here. Safe to disable.
                .csrf(AbstractHttpConfigurer::disable)

                // ── URL AUTHORIZATION RULES ───────────────────────────────────────
                // Rules are checked TOP TO BOTTOM. First match wins.
                .authorizeHttpRequests(auth -> auth

                        // Public: no login needed
                        .requestMatchers("/api/auth/**").permitAll()      // register, login
                        .requestMatchers("/api/public/**").permitAll()    // public info
                        .requestMatchers("/h2-console/**").permitAll()    // H2 browser
                        .requestMatchers("/login", "/logout").permitAll() // login page
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // CORS preflight

                        // Role-based access
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")

                        // Anything else → must be logged in
                        .anyRequest().authenticated()
                )

                // ── SESSION: STATELESS ────────────────────────────────────────────
                // Don't create HTTP sessions. JWT handles authentication, not cookies.
                // Each request must carry its own JWT.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── AUTHENTICATION PROVIDER ────────────────────────────────────────
                // Tell Spring which UserDetailsService and PasswordEncoder to use
                .authenticationProvider(authenticationProvider())



                // ── JWT FILTER ────────────────────────────────────────────────────
                // Run our JWT filter BEFORE Spring's default login filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)


                // ── H2 CONSOLE FIX ────────────────────────────────────────────────
                // H2 uses HTML frames, which Spring Security blocks by default
                .headers(headers ->
                        headers.frameOptions(frame -> frame.disable()));


        return http.build();

    }




    /**
     * BEAN 2: PasswordEncoder (BCrypt)
     *
     * WHY BCRYPT?
     * 1. It's one-way: "john123" → "$2a$10$..." (cannot reverse it)
     * 2. It's SLOW on purpose (makes brute force attacks take years)
     * 3. It adds a random "salt" so same password gives different hash each time
     *
     * BCrypt cost factor = 10 (default). Each +1 doubles the computation time.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }





    /**
     * BEAN 3: AuthenticationProvider
     *
     * This connects two things:
     *   - WHERE to find users (CustomUserDetailsService → database)
     *   - HOW to check passwords (BCryptPasswordEncoder)
     *
     * Spring Security uses this when AuthenticationManager.authenticate() is called.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }


    /**
     * BEAN 5: CORS Configuration
     * <p>
     * WHY CORS?
     * Browser security blocks requests from different origins.
     * React runs on localhost:5173, API runs on localhost:8080.
     * Different ports = different "origins" = blocked by browser!
     * This config tells the browser: "It's okay, trust localhost:5173"
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));  // React dev server
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
