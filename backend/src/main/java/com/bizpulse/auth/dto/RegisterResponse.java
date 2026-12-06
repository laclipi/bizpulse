package com.bizpulse.auth.dto;

public record RegisterResponse(
        Long userId,
        String name,
        String email,
        Long businessId,
        String businessName,
        String role) {
}