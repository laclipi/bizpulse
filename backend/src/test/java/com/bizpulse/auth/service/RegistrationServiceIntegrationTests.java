
package com.bizpulse.auth.service;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.membership.repository.BusinessMembershipRepository;
import com.bizpulse.module.service.BusinessModuleService;
import com.bizpulse.user.repository.UserRepository;

@SpringBootTest
class RegistrationServiceIntegrationTests {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private BusinessMembershipRepository membershipRepository;

    // Sustituimos el servicio real para provocar un fallo controlado
    // después de haber creado el usuario, la empresa y la membresía.
    @MockitoBean
    private BusinessModuleService businessModuleService;

    @Test
    void shouldRollbackRegistrationWhenModuleInitializationFails() {

        // Guardamos el estado inicial de las tablas.
        long usersBefore = userRepository.count();
        long businessesBefore = businessRepository.count();
        long membershipsBefore = membershipRepository.count();

        String uniqueEmail = "rollback-" + UUID.randomUUID() + "@bizpulse.local";

        // Simulamos un fallo al inicializar los módulos de la empresa.
        doThrow(new IllegalStateException("Simulated module initialization failure"))
                .when(businessModuleService)
                .initializeModules(any(Business.class));

        // El registro debe fallar y propagar la excepción.
        assertThrows(IllegalStateException.class, () -> registrationService.register(
                "Rollback Test",
                uniqueEmail,
                "BizPulse123!",
                "Empresa Rollback Test"));

        // Comprobamos que PostgreSQL no conserva ningún dato parcial.
        assertEquals(usersBefore, userRepository.count());
        assertEquals(businessesBefore, businessRepository.count());
        assertEquals(membershipsBefore, membershipRepository.count());
    }
}
