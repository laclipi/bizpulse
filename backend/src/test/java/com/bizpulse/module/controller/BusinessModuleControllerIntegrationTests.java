package com.bizpulse.module.controller;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.auth.service.RegistrationService;
import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.repository.BusinessMembershipRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BusinessModuleControllerIntegrationTests {

    private static final String MODULES_URL = "/api/v1/businesses/";

    @Test
    void shouldAllowOwnerToListBusinessModules() throws Exception {
        TestBusiness business = createTestBusiness("modules-owner");

        mockMvc.perform(get(MODULES_URL + business.businessId() + "/modules")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[*].code").value(
                        org.hamcrest.Matchers.containsInAnyOrder(
                                "CUSTOMERS", "SALES", "EXPENSES", "DASHBOARD")));
    }

    @Test
    void shouldAllowEmployeeToListBusinessModules() throws Exception {
        TestBusiness employee = createMemberWithRole(
                "modules-employee", MembershipRole.EMPLOYEE);

        mockMvc.perform(get(MODULES_URL + employee.businessId() + "/modules")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + employee.token())
                .header("X-Business-Id", employee.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void shouldAllowOwnerToEnableModule() throws Exception {
        TestBusiness business = createTestBusiness("modules-enable");

        mockMvc.perform(patch(MODULES_URL + business.businessId() + "/modules/SALES")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "enabled": true
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SALES"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.activatedAt").isNotEmpty());
    }

    @Test
    void shouldRejectAdminWhenUpdatingModule() throws Exception {
        TestBusiness admin = createMemberWithRole(
                "modules-admin", MembershipRole.ADMIN);

        mockMvc.perform(patch(MODULES_URL + admin.businessId() + "/modules/SALES")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                .header("X-Business-Id", admin.businessId().toString())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "enabled": false
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeWhenUpdatingModule() throws Exception {
        TestBusiness employee = createMemberWithRole(
                "modules-employee-update", MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MODULES_URL + employee.businessId() + "/modules/SALES")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + employee.token())
                .header("X-Business-Id", employee.businessId().toString())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "enabled": false
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnForbiddenWhenUpdatingAnotherBusinessModule() throws Exception {
        TestBusiness owner = createTestBusiness("modules-isolation-owner");
        TestBusiness otherBusiness = createTestBusiness("modules-isolation-other");

        mockMvc.perform(patch(MODULES_URL + otherBusiness.businessId() + "/modules/SALES")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "enabled": false
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownModule() throws Exception {
        TestBusiness business = createTestBusiness("modules-not-found");

        mockMvc.perform(patch(MODULES_URL + business.businessId() + "/modules/UNKNOWN")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "enabled": true
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private BusinessMembershipRepository membershipRepository;

    private TestBusiness createTestBusiness(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Module Test User",
                email,
                "BizPulse123!",
                "Empresa " + prefix);

        String token = createToken(
                registration.user().getId().toString(),
                registration.user().getName(),
                registration.user().getEmail());

        return new TestBusiness(
                registration.business().getId(),
                token,
                email);
    }

    private TestBusiness createMemberWithRole(String prefix, MembershipRole role) {
        TestBusiness business = createTestBusiness(prefix + "-business");

        String email = prefix + "-member-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Additional Test User",
                email,
                "BizPulse123!",
                "Empresa adicional " + prefix);

        Business targetBusiness = businessRepository
                .findById(business.businessId())
                .orElseThrow(() -> new IllegalStateException("Test business not found"));

        membershipRepository.save(
                new BusinessMembership(registration.user(), targetBusiness, role));

        String token = createToken(
                registration.user().getId().toString(),
                registration.user().getName(),
                registration.user().getEmail());

        return new TestBusiness(business.businessId(), token, email);
    }

    private String createToken(String userId, String name, String email) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bizpulse-api")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .subject(userId)
                .claim("name", name)
                .claim("email", email)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims))
                .getTokenValue();
    }

    private record TestBusiness(
            Long businessId,
            String token,
            String email) {
    }
}