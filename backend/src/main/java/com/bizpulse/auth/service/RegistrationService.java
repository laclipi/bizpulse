
package com.bizpulse.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.repository.BusinessMembershipRepository;
import com.bizpulse.module.service.BusinessModuleService;
import com.bizpulse.user.User;
import com.bizpulse.user.service.UserService;

@Service
public class RegistrationService {

    private final UserService userService;
    private final BusinessRepository businessRepository;
    private final BusinessMembershipRepository membershipRepository;
    private final BusinessModuleService businessModuleService;

    public RegistrationService(
            UserService userService,
            BusinessRepository businessRepository,
            BusinessMembershipRepository membershipRepository,
            BusinessModuleService businessModuleService) {
        this.userService = userService;
        this.businessRepository = businessRepository;
        this.membershipRepository = membershipRepository;
        this.businessModuleService = businessModuleService;
    }

    /**
     * Registra un usuario y crea su primera empresa.
     *
     * Toda la operación comparte una única transacción.
     * Si falla cualquier paso, se revierten los cambios anteriores.
     */
    @Transactional
    public RegistrationResult register(
            String name,
            String email,
            String password,
            String businessName) {

        // 1. Crear el usuario con la contraseña cifrada mediante BCrypt.
        User user = userService.register(name, email, password);

        // 2. Crear la empresa asociada al nuevo usuario.
        Business business = businessRepository.save(
                new Business(businessName.trim()));

        // 3. Asignar al usuario el rol OWNER.
        BusinessMembership membership = new BusinessMembership(
                user,
                business,
                MembershipRole.OWNER);

        membershipRepository.save(membership);

        // 4. Inicializar los módulos de la empresa.
        businessModuleService.initializeModules(business);

        // Devolver las entidades necesarias para construir la respuesta HTTP.
        return new RegistrationResult(user, business, membership);
    }
}
