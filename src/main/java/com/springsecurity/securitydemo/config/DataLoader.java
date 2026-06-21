package com.springsecurity.securitydemo.config;

import com.springsecurity.securitydemo.entity.AppUser;
import com.springsecurity.securitydemo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * CommandLineRunner runs once when the app starts.
 * We use it to create test users so we can test right away.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createUserIfNotExists("admin",    "admin123",   "ROLE_ADMIN");
        createUserIfNotExists("user",     "user123",    "ROLE_USER");
        createUserIfNotExists("john",     "john123",    "ROLE_USER");

        log.info("");
        log.info("╔══════════════════════════════════════════════╗");
        log.info("║         TEST USERS CREATED                   ║");
        log.info("╠══════════════════════════════════════════════╣");
        log.info("║  ADMIN → username: admin  | pass: admin123   ║");
        log.info("║  USER  → username: user   | pass: user123    ║");
        log.info("║  USER  → username: john   | pass: john123    ║");
        log.info("╠══════════════════════════════════════════════╣");
        log.info("║  H2 Console: http://localhost:8080/h2-console║");
        log.info("║  JDBC URL:   jdbc:h2:mem:securitydb          ║");
        log.info("╚══════════════════════════════════════════════╝");
    }

    private void createUserIfNotExists(String username, String password, String role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            AppUser user = new AppUser(
                    username,
                    passwordEncoder.encode(password),
                    role.replace("ROLE_", "").trim().toUpperCase()
            );
            userRepository.save(user);
        }
    }
}
