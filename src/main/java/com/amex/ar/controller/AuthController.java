package com.amex.ar.controller;

import com.amex.ar.dto.request.LoginRequestDTO;
import com.amex.ar.dto.response.AuthResponseDTO;
import com.amex.ar.security.JwtService;
import com.amex.ar.security.User;
import com.amex.ar.security.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Authenticate a user and return a JWT token.
     *
     * POST /api/auth/login
     * Body: { "username": "admin", "password": "secret123" }
     * Returns: { "token": "eyJhbG...", "username": "admin", "role": "ROLE_ADMIN", "message": "Login successful" }
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            // Authenticate credentials via AuthenticationManager
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Load UserDetails and generate JWT
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            String token = jwtService.generateToken(userDetails);

            // Fetch the role from the DB entity
            User user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow();

            return ResponseEntity.ok(AuthResponseDTO.builder()
                    .token(token)
                    .username(user.getUsername())
                    .role(user.getRole())
                    .message("Login successful")
                    .build());

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(AuthResponseDTO.builder()
                            .message("Invalid username or password")
                            .build());
        }
    }

    /**
     * Register a new user and return a JWT token (auto-login after registration).
     *
     * POST /api/auth/register
     * Body: { "username": "newuser", "password": "pass123", "role": "ROLE_USER" }
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(AuthResponseDTO.builder()
                            .message("Username already exists")
                            .build());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("ROLE_USER");
        }
        userRepository.save(user);

        // Auto-login: generate JWT for the newly registered user
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtService.generateToken(userDetails);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AuthResponseDTO.builder()
                        .token(token)
                        .username(user.getUsername())
                        .role(user.getRole())
                        .message("User registered successfully")
                        .build());
    }
}
