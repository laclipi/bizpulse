package com.bizpulse.auth.dto;

public record CurrentUserResponse(
        Long userId,
        String name,
        String email) {
}