package com.movieticket.auth;

import com.movieticket.security.JwtService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(String name, String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        UserRecord user;
        try {
            user = users.create(name.trim(), normalizedEmail, passwordEncoder.encode(password));
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        return response(user);
    }

    public AuthResponse login(String email, String password) {
        UserRecord user = users.findByEmail(normalizeEmail(email))
                .filter(candidate -> passwordEncoder.matches(password, candidate.passwordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Email or password is incorrect."));
        return response(user);
    }

    public PublicUser currentUser(String email) {
        UserRecord user = users.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        return publicUser(user);
    }

    private AuthResponse response(UserRecord user) {
        return new AuthResponse(jwtService.issue(user.email()), "Bearer", publicUser(user));
    }

    private PublicUser publicUser(UserRecord user) {
        return new PublicUser(user.id(), user.name(), user.email(), "customer");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public record PublicUser(UUID id, String name, String email, String role) {}
    public record AuthResponse(String token, String tokenType, PublicUser user) {}
}
