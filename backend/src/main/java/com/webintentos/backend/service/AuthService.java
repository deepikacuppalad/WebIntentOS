
package com.webintentos.backend.service;

import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.webintentos.backend.entity.User;
import com.webintentos.backend.permission.UserRole;
import com.webintentos.backend.repository.UserRepository;
import com.webintentos.backend.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User register(String name, String email, String password) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                    "Name, email and a password of at least 8 characters are required."
            );
        }

        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        String encryptedPassword = passwordEncoder.encode(password);

        User user = new User(
                name.trim(),
                normalizedEmail,
                encryptedPassword,
                UserRole.USER
        );

        return userRepository.save(user);
    }

    public Map<String, Object> login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Invalid email or password."
        ));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return Map.of(
                "message", "Login successful!",
                "token", token,
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        );
    }
}
