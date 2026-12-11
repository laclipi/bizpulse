
package com.bizpulse.authorization;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.repository.BusinessMembershipRepository;
import com.bizpulse.tenant.BusinessContext;

@Service("businessAuthorization")
public class BusinessAuthorizationService {

    private final BusinessMembershipRepository membershipRepository;

    public BusinessAuthorizationService(
            BusinessMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    /**
     * Comprueba que la empresa solicitada coincide con la activa
     * y que el usuario tiene uno de los roles permitidos.
     */
    public boolean hasRole(Long businessId, MembershipRole... allowedRoles) {

        // Si hay contexto activo, la URL debe referirse a esa misma empresa.
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context != null) {
            if (!context.businessId().equals(businessId)) {
                return false;
            }

            return containsRole(context.role(), allowedRoles);
        }

        // Compatibilidad para llamadas sin contexto activo.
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
     * Comprueba si el usuario puede gestionar los miembros
     * de la empresa activa.
     */
    public boolean canManageMembers() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            return false;
        }

        return context.role() == MembershipRole.OWNER
                || context.role() == MembershipRole.ADMIN;
    }

    /**
     * Comprueba si el usuario puede modificar los roles
     * de los miembros de la empresa activa.
     */
    public boolean canManageMemberRoles() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        return context != null
                && context.role() == MembershipRole.OWNER;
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

    /**
     * Comprueba si el usuario es OWNER de la empresa solicitada.
     */
    public boolean isOwner(Long businessId) {
        return hasRole(businessId, MembershipRole.OWNER);
    }
}
