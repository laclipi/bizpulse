
package com.bizpulse.membership.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.dto.MembershipResponse;
import com.bizpulse.membership.repository.BusinessMembershipRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class BusinessMembershipService {

    private final BusinessMembershipRepository membershipRepository;

    public BusinessMembershipService(
            BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> findAllMembers() {
        Long businessId = getActiveBusinessId();

        return membershipRepository.findAllByBusinessId(businessId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Long getActiveBusinessId() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            throw new IllegalStateException("No active business context");
        }

        return context.businessId();
    }

    private MembershipResponse toResponse(BusinessMembership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getUser().getId(),
                membership.getUser().getName(),
                membership.getUser().getEmail(),
                membership.getRole(),
                membership.getJoinedAt());
    }
}
