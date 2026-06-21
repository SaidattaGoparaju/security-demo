package com.springsecurity.securitydemo.repository;

import com.springsecurity.securitydemo.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * WHY THIS EXISTS:
 * Spring Data JPA auto-generates the SQL for us.
 * We just write method names and Spring figures out the SQL.
 *
 * findByUsername("john") → SELECT * FROM users WHERE username = 'john'
 *
 * Optional<AppUser> means: might return a user, might return empty.
 * We handle both cases safely.
 */
public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

}
