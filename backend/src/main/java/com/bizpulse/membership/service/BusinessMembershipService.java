package com.bizpulse.membership.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.common.exception.MembershipAlreadyExistsException;
import com.bizpulse.common.exception.ResourceNotFoundException;
import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.dto.AddMemberRequest;
import com.bizpulse.membership.dto.MembershipResponse;
import com.bizpulse.membership.dto.UpdateMemberRoleRequest;
import com.bizpulse.membership.repository.BusinessMembershipRepository;
import com.bizpulse.tenant.BusinessContext;
import com.bizpulse.user.User;
import com.bizpulse.user.repository.UserRepository;

@Service
public class BusinessMembershipService {

    private final BusinessMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;

    public BusinessMembershipService(
            BusinessMembershipRepository membershipRepository,
            UserRepository userRepository,
            BusinessRepository businessRepository) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> findAllMembers() {
        Long businessId = getActiveBusinessId();

        return membershipRepository.findAllByBusinessId(businessId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MembershipResponse addMember(AddMemberRequest request) {
        Long businessId = getActiveBusinessId();

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No user found with email " + normalizedEmail));

        if (membershipRepository.existsByUserIdAndBusinessId(
                user.getId(), businessId)) {
            throw new MembershipAlreadyExistsException(
                    "User is already a member of this business");
        }

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active business not found"));

        BusinessMembership membership = new BusinessMembership(
                user,
                business,
                MembershipRole.EMPLOYEE);

        try {
            return toResponse(membershipRepository.saveAndFlush(membership));
        } catch (DataIntegrityViolationException exception) {
            throw new MembershipAlreadyExistsException(
                    "User is already a member of this business");
        }
    }

    @Transactional
    public MembershipResponse updateMemberRole(
            Long membershipId,
            UpdateMemberRoleRequest request) {

        Long businessId = getActiveBusinessId();

        BusinessMembership membership = membershipRepository
                .findByIdAndBusinessId(membershipId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Membership not found in active business"));

        if (membership.getRole() == MembershipRole.OWNER) {
            throw new IllegalArgumentException(
                    "The role of an OWNER cannot be changed");
        }

        if (request.role() == MembershipRole.OWNER) {
            throw new IllegalArgumentException(
                    "Cannot assign the OWNER role through this operation");
        }

        membership.changeRole(request.role());

        return toResponse(membership);
    }

        @Transactional
    public void removeMember(Long membershipId) {
        Long businessId = getActiveBusinessId();

        BusinessMembership membership = membershipRepository
                .findByIdAndBusinessId(membershipId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Membership not found in active business"));

        if (membership.getRole() == MembershipRole.OWNER) {
            throw new IllegalArgumentException(
                    "An OWNER cannot be removed from the business");
        }

        membershipRepository.delete(membership);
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