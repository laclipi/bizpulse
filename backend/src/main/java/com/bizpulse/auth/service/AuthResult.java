package com.bizpulse.auth.service;

import com.bizpulse.user.User;

public record AuthResult(
        User user,
        String accessToken,
        long expiresIn) {
}