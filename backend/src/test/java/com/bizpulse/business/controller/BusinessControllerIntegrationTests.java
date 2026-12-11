
package com.bizpulse.business.controller;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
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
class BusinessControllerIntegrationTests {

    private static final String BUSINESS_URL = "/api/v1/businesses/";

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

    @Test
    void shouldAllowOwnerToUpdateBusinessName() throws Exception {
        TestBusiness business = createTestBusiness("business-update-owner");

        mockMvc.perform(patch(BUSINESS_URL + business.businessId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Nuevo nombre"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.businessId").value(business.businessId()))
                .andExpect(jsonPath("$.businessName").value("Nuevo nombre"));
    }

    @Test
    void shouldRejectAdminWhenUpdatingBusinessName() throws Exception {
        TestBusiness admin = createMemberWithRole(
                "business-update-admin", MembershipRole.ADMIN);

        mockMvc.perform(patch(BUSINESS_URL + admin.businessId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                .header("X-Business-Id", admin.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Nombre no autorizado"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeWhenUpdatingBusinessName() throws Exception {
        TestBusiness employee = createMemberWithRole(
                "business-update-employee", MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(BUSINESS_URL + employee.businessId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + employee.token())
                .header("X-Business-Id", employee.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Nombre no autorizado"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectBlankBusinessName() throws Exception {
        TestBusiness business = createTestBusiness("business-update-blank");

        mockMvc.perform(patch(BUSINESS_URL + business.businessId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "   "
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectBusinessNameLongerThan150Characters() throws Exception {
        TestBusiness business = createTestBusiness("business-update-long");
        String longName = "A".repeat(151);

        mockMvc.perform(patch(BUSINESS_URL + business.businessId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "%s"
                        }
                        """.formatted(longName)))
                .andExpect(status().isBadRequest());
    }

    private TestBusiness createTestBusiness(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Business Test User",
                email,
                "BizPulse123!",
                "Empresa " + prefix);

        String token = createToken(
                registration.user().getId().toString(),
                registration.user().getName(),
                registration.user().getEmail());

        return new TestBusiness(registration.business().getId(), token);
    }

    private TestBusiness createMemberWithRole(String prefix, MembershipRole role) {
        TestBusiness business = createTestBusiness(prefix + "-business");

        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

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

        return new TestBusiness(business.businessId(), token);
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

    private record TestBusiness(Long businessId, String token) {
    }
}
