package com.springsecurity.securitydemo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * WHY THIS CLASS EXISTS:
 * This is the "users" table in the database.
 * Every registered user = one row here.
 *
 * AUTHENTICATION uses this: Spring loads the user from here to check password.
 * AUTHORIZATION uses this: The "role" field decides what they can access.
 */
/**
 * This class describes one row in the "app_users" table.
 * Spring Data JPA reads this class and creates the table for us automatically.
 *
 * Note: we never store the plain password here. By the time it reaches this
 * class, it is already encoded (hashed) by BCryptPasswordEncoder.
 */
@Entity
@Table(name = "users")
@NoArgsConstructor
@Getter
@Setter
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    // NEVER store plain text! Always BCrypt encoded.
    @Column(nullable = false)
    private String password;

    private String email;

    // Spring Security needs "ROLE_" prefix.
    // hasRole('USER') internally checks for "ROLE_USER"
    private String role;

    public AppUser(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }



}
