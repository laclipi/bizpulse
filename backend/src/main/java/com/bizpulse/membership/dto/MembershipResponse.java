
package com.bizpulse.membership.dto;

import java.time.LocalDateTime;

import com.bizpulse.membership.MembershipRole;

public record MembershipResponse(
        Long membershipId,
        Long userId,
        String name,
        String email,
        MembershipRole role,
        LocalDateTime joinedAt) {
}
