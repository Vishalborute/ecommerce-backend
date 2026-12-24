package com.example.vishal.ecommerce_backend.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @NotBlank(message = "name cannot be blank")
    private String name;

    @NotBlank(message = "password is required")
    @Email(message = "invalid email format")
    private String email;

    @Pattern(
            regexp = "^[0-9]{10}$",
            message = "invalid phone number"
    )
    private String phoneNumber;


}
