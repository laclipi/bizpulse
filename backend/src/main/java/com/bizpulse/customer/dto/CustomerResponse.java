
package com.bizpulse.customer.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        Long businessId,
        String name,
        String surname,
        String email,
        String phone,
        String address,
        String taxId,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
