package com.ecommerce.authservice.core.service.impl;

import com.ecommerce.authservice.core.dto.AuthResponse;
import com.ecommerce.authservice.core.dto.RegisterRequest;
import com.ecommerce.authservice.core.entity.Role;
import com.ecommerce.authservice.core.entity.User;
import com.ecommerce.authservice.core.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.ecommerce.authservice.config.JwtService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Spy
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@ecommerce.com");
        request.setPassword("plainTextPassword");
    }

    @Test
    @DisplayName("Should successfully register a new user and apply BCrypt hashing")
    void registerUser_Success_HashesPassword() {

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);

        User savedUser = new User();
        savedUser.setUsername(request.getUsername());
        savedUser.setEmail(request.getEmail());
        savedUser.setRole(Role.ROLE_USER);

        savedUser.setPassword(passwordEncoder.encode(request.getPassword()));

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("mockToken");

        AuthResponse response = authService.registerUser(request);

        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
        assertEquals(Role.ROLE_USER, response.getRole());

        verify(passwordEncoder, times(2)).encode("plainTextPassword"); 
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw Exception when attempting to register an already existing email")
    void registerUser_DuplicateEmail_ThrowsException() {

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.registerUser(request);
        });

        assertEquals("Identity conflict: Email address is already registered.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }
}
