package com.bizpulse.auth.service;

import com.bizpulse.business.Business;
import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.user.User;

/**
 * Resultado interno del proceso de registro.
 *
 * Agrupa las entidades creadas para que el controlador
 * pueda construir la respuesta HTTP sin consultar repositorios.
 */
public record RegistrationResult(
        User user,
        Business business,
        BusinessMembership membership) {
}