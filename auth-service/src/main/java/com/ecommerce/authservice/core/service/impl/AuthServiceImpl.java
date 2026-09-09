package com.ecommerce.authservice.core.service.impl;

import com.ecommerce.authservice.config.JwtService;
import com.ecommerce.authservice.core.dto.AuthResponse;
import com.ecommerce.authservice.core.dto.LoginRequest;
import com.ecommerce.authservice.core.dto.RegisterRequest;
import com.ecommerce.authservice.core.entity.Role;
import com.ecommerce.authservice.core.entity.User;
import com.ecommerce.authservice.core.exception.AuthenticationFailedException;
import com.ecommerce.authservice.core.exception.UserAlreadyExistsException;
import com.ecommerce.authservice.core.repository.UserRepository;
import com.ecommerce.authservice.core.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Identity conflict: Username is already taken.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Identity conflict: Email address is already registered.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.ROLE_USER);

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole(),
                token,
                "Registration successful. Identity securely archived."
        );
    }

    @Override
    public AuthResponse authenticateUser(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthenticationFailedException("Authentication denied: Identity not found."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationFailedException("Authentication denied: Invalid cryptographic credential.");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                token,
                "Authentication verified. Session granted."
        );
    }
}
