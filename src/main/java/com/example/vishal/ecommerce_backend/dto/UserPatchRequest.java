package com.example.vishal.ecommerce_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserPatchRequest {
    private String name;

    @Email(message = "Invalid email format")
    private String email;

    private String password;

    @Pattern(
            regexp = "^[0-9]{10}",
            message = "phone number must contain 10 digits"
    )
    private String phoneNumber;

}
