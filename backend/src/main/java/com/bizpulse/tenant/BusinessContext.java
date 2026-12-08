
package com.bizpulse.tenant;

import com.bizpulse.membership.MembershipRole;

/**
 * Mantiene los datos de la empresa activa durante una petición.
 *
 * ThreadLocal evita compartir el contexto entre peticiones
 * atendidas por distintos hilos.
 */
public final class BusinessContext {

    private static final ThreadLocal<BusinessContextData> CONTEXT = new ThreadLocal<>();

    private final Long businessId;
    private final Long userId;
    private final MembershipRole role;

    private BusinessContext(Long businessId, Long userId, MembershipRole role) {
        this.businessId = businessId;
        this.userId = userId;
        this.role = role;
    }

    public static void set(Long businessId, Long userId, MembershipRole role) {
        CONTEXT.set(new BusinessContextData(businessId, userId, role));
    }

    public static BusinessContextData get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }

    public record BusinessContextData(
            Long businessId,
            Long userId,
            MembershipRole role) {
    }
}
