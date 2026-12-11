package com.bizpulse.membership.dto;

import com.bizpulse.membership.MembershipRole;

import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull(message = "Role is required") MembershipRole role) {
}