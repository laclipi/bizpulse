
package com.bizpulse.membership.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.membership.BusinessMembership;

public interface BusinessMembershipRepository
                extends JpaRepository<BusinessMembership, Long> {

        List<BusinessMembership> findAllByUserId(Long userId);

        List<BusinessMembership> findAllByBusinessId(Long businessId);

        Optional<BusinessMembership> findByUserIdAndBusinessId(
                        Long userId,
                        Long businessId);

        boolean existsByUserIdAndBusinessId(Long userId, Long businessId);

        Optional<BusinessMembership> findByIdAndBusinessId(
                        Long id,
                        Long businessId);

}
