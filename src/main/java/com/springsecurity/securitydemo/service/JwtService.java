package com.springsecurity.securitydemo.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

// Why it exists: Creates JWT tokens after login, and reads/validates tokens on every request.

/**
 * Everything related to creating and reading JWT tokens lives here.
 *
 * Think of a JWT like a sealed, signed envelope:
 *  - We write the username inside it ("subject").
 *  - We sign the envelope with a secret key only the server knows.
 *  - The browser carries this envelope around and shows it on every request.
 *  - We never trust the envelope blindly - we always re-check the seal (signature).
 */

/**
 * ═══════════════════════════════════════════════════════
 * WHY JWT? — UNDERSTANDING THE PROBLEM IT SOLVES
 * ═══════════════════════════════════════════════════════
 *
 * OLD WAY (Sessions):
 *   Login → Server saves session in memory → Gives client a session ID cookie
 *   Problem: If you have 3 servers, session is only on server 1.
 *            User hits server 2 → not logged in! Doesn't scale.
 *
 * JWT WAY (Stateless):
 *   Login → Server creates a SIGNED TOKEN → Client stores it
 *   Every request: client sends token → server VERIFIES signature → done
 *   No database check needed! Works with 100 servers.
 *
 * JWT STRUCTURE: header.payload.signature
 *   header:    { "alg": "HS256", "typ": "JWT" }
 *   payload:   { "sub": "john", "role": "ROLE_USER", "exp": 1234567890 }
 *   signature: HMAC(base64(header) + "." + base64(payload), secret)
 *
 * The SIGNATURE is what makes it tamper-proof.
 * If anyone changes the payload, the signature won't match.
 *
 * ─────────────────────────────────────────────────────
 * WHAT IS STORED IN THE TOKEN:
 *   - username (subject)
 *   - role
 *   - issued at (when created)
 *   - expiration (when it expires)
 *
 * NOTE: JWT payload is BASE64 encoded, NOT encrypted.
 * Anyone can read it! So NEVER put passwords in JWT.
 * ═══════════════════════════════════════════════════════
 */

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Called after successful login.
     * Creates a signed JWT with the username and role embedded.
     */
    public String generateToken(String username, String role) {
        Map<String , Object> extraClaims = new HashMap<>();
        extraClaims.put("role", role);

        return Jwts.builder()
                .claims(extraClaims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    // ─── VALIDATE TOKEN ──────────────────────────────────────────────────
    /**
     * Returns true if:
     * 1. Token username matches the user we loaded from DB
     * 2. Token is not expired
     */

    public boolean isTokenValid(String token, UserDetails user) {
        final String username = extractUsername(token);
        return username.equals(user.getUsername()) &&  !isTokenExpired(token);
    }


    // ─── EXTRACT DATA FROM TOKEN ──────────────────────────────────────────
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }


    public Claims extractAllClaims(String token) {
        // This will throw if token is tampered with or expired
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ─── PRIVATE HELPERS ─────────────────────────────────────────────────

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }


    /**
     * Convert our secret string into a cryptographic key.
     * The key must be at least 32 characters for HS256 algorithm.
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }


    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }





}
