package com.springsecurity.securitydemo.service;

import com.springsecurity.securitydemo.entity.AppUser;
import com.springsecurity.securitydemo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ═══════════════════════════════════════════════════════
 * WHY THIS CLASS EXISTS — THE BRIDGE PATTERN
 * ═══════════════════════════════════════════════════════
 *
 * Spring Security does NOT know about our database.
 * It only knows about "UserDetails" (its own interface).
 *
 * Our AppUser (database) ──► this class ──► UserDetails (Spring Security)
 *
 * When someone tries to log in, Spring Security calls loadUserByUsername().
 * We find the user in our DB and convert them to UserDetails.
 *
 * AUTHENTICATION FLOW:
 * 1. User sends: { username: "john", password: "john123" }
 * 2. Spring calls: loadUserByUsername("john")
 * 3. We find AppUser from DB
 * 4. We return UserDetails with their encoded password
 * 5. Spring compares passwords using BCrypt
 * 6. If match → authenticated!
 */

/**
 * Spring Security does not know about our AppUser class.
 * This class is the "translator": it takes a username, looks up our
 * AppUser in the database, and turns it into a UserDetails object that
 * Spring Security understands.
 *
 */

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;


    /**
     * Locates the user based on the username. In the actual implementation, the search
     * may possibly be case sensitive, or case insensitive depending on how the
     * implementation instance is configured. In this case, the <code>UserDetails</code>
     * object that comes back may have a username that is of a different case than what
     * was actually requested..
     *
     * @param username the username identifying the user whose data is required.
     * @return a fully populated user record (never <code>null</code>)
     * @throws UsernameNotFoundException if the user could not be found or the user has no
     *                                   GrantedAuthority
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Find in our database
        AppUser appUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + username));

        // Spring Security expects role names to start with "ROLE_"
        return new User(
                appUser.getUsername(),
                appUser.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + appUser.getRole()))
        );

        //Spring calls this automatically during login to verify credentials.
    }
}
