package com.ecommerce.authservice.core.dto;

import com.ecommerce.authservice.core.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String username;
    private String email;
    private Role role;
    private String token;
    private String message;
}
