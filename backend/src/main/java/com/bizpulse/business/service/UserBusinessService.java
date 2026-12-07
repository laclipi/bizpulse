package com.bizpulse.business.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.dto.UserBusinessResponse;
import com.bizpulse.membership.repository.BusinessMembershipRepository;

@Service
public class UserBusinessService {

    private final BusinessMembershipRepository membershipRepository;

    public UserBusinessService(BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public List<UserBusinessResponse> findBusinessesByUserId(Long userId) {
        return membershipRepository.findAllByUserId(userId)
                .stream()
                .map(membership -> new UserBusinessResponse(
                        membership.getBusiness().getId(),
                        membership.getBusiness().getName(),
                        membership.getRole().name()))
                .toList();
    }
}