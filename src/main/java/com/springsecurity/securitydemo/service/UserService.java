package com.springsecurity.securitydemo.service;

//Two methods:
//
//register(RegisterRequest):
//· Check if username already exists
//· Encode password with passwordEncoder.encode()
//· Save new AppUser to DB
//
//login(LoginRequest):
//· Call authenticationManager.authenticate() — this checks username+password automatically
//· If it doesn't throw → credentials are correct
//· Load user from DB
//· Call jwtService.generateToken() to create JWT
//· Return AuthResponse with token

import com.springsecurity.securitydemo.dto.LoginRequest;
import com.springsecurity.securitydemo.dto.RegisterRequest;
import com.springsecurity.securitydemo.dto.AuthResponse;
import com.springsecurity.securitydemo.entity.AppUser;
import com.springsecurity.securitydemo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public String register(RegisterRequest request) {
        if(userRepository.findByUsername(request.getUsername()).isPresent()){
            throw new RuntimeException("Username already taken: " + request.getUsername());
        }

        String roleString = (request.getRole() != null && !request.getRole().isBlank())
                ? request.getRole().replace("ROLE_", "").trim().toUpperCase()
                : "USER";  // Default role



        AppUser user = new AppUser(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),  // encode here!
                roleString
        );


        userRepository.save(user);
        log.info("New user registered: {} with role {}", request.getUsername(), roleString);
        return "User registered successfully!";


    }


    /**
     * LOGIN — verify credentials and return a JWT.
     *
     * authenticationManager.authenticate() does ALL the work:
     *   1. Calls CustomUserDetailsService.loadUserByUsername(username)
     *   2. Encodes the raw password with BCrypt
     *   3. Compares with stored hash
     *   4. Throws BadCredentialsException if wrong
     *
     * If we reach the next line, credentials are CORRECT.
     */
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole());

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getRole(),
                "Login successful!"
        );
    }

    /**
     * Get all users — used by admin only.
     * Password is part of AppUser but we send the whole object here.
     * In a real app, use a DTO that excludes the password field.
     */
    public List<AppUser> getAllUsers() {
        return userRepository.findAll();
    }
}
