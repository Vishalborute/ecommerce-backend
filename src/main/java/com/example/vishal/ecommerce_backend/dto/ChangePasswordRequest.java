package com.example.vishal.ecommerce_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {


    @NotBlank(message = "Current password cannot be blank")
    private String currentPassword;

    @NotBlank(message = "new password is required")
    @Size(min = 8, message = "password must be at least of 8 character")
    private String newPassword;
}
