package com.example.vishal.ecommerce_backend.dto;

import com.example.vishal.ecommerce_backend.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private Long userId;
    private String name;
    private String email;
    private String phoneNumber;
    private Role role;
    private LocalDateTime createdAt;

    public UserResponse(Long userId, @NotBlank(message = "name is required")
    String name, @NotBlank(message = "Email is required") @Email(message = "invalid email format") String email) {
    }
}
