package com.bizpulse.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Name is required") @Size(max = 120, message = "Name cannot exceed 120 characters") String name,

        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") @Size(max = 255, message = "Email cannot exceed 255 characters") String email,

        @NotBlank(message = "Password is required") @Size(min = 8, max = 72, message = "Password must contain between 8 and 72 characters") String password,

        @NotBlank(message = "Business name is required") @Size(max = 150, message = "Business name cannot exceed 150 characters") String businessName

) {
}