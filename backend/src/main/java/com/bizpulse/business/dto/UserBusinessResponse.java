package com.bizpulse.business.dto;

public record UserBusinessResponse(
        Long businessId,
        String businessName,
        String role) {
}