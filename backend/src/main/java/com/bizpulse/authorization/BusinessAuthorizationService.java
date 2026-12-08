
package com.bizpulse.authorization;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.repository.BusinessMembershipRepository;

@Service("businessAuthorization")
public class BusinessAuthorizationService {

    private final BusinessMembershipRepository membershipRepository;

    public BusinessAuthorizationService(
            BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    /**
     * Comprueba que el usuario autenticado pertenece a la empresa
     * y tiene uno de los roles permitidos.
     *
     * La identidad se obtiene del JWT validado por Spring Security,
     * nunca de un userId enviado por el cliente.
     */
    public boolean hasRole(Long businessId, MembershipRole... allowedRoles) {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return false;
        }

        Long userId;
        try {
            userId = Long.valueOf(jwtAuthentication.getToken().getSubject());
        } catch (NumberFormatException exception) {
            return false;
        }

        return membershipRepository.findByUserIdAndBusinessId(userId, businessId)
                .map(BusinessMembership::getRole)
                .filter(role -> containsRole(role, allowedRoles))
                .isPresent();
    }

    private boolean containsRole(
            MembershipRole userRole,
            MembershipRole[] allowedRoles) {

        for (MembershipRole allowedRole : allowedRoles) {
            if (userRole == allowedRole) {
                return true;
            }
        }

        return false;
    }

    /**
     * Comprueba únicamente la pertenencia a la empresa,
     * independientemente del rol.
     */
    public boolean isMember(Long businessId) {
        return hasRole(
                businessId,
                MembershipRole.OWNER,
                MembershipRole.ADMIN,
                MembershipRole.EMPLOYEE);
    }
}
