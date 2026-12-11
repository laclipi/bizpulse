package com.bizpulse.module.dto;

import java.time.LocalDateTime;

public record BusinessModuleResponse(
        Long id,
        String code,
        String name,
        String description,
        boolean enabled,
        LocalDateTime activatedAt) {
}