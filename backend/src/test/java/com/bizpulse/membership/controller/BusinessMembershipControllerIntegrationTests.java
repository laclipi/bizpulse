
package com.bizpulse.membership.controller;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class BusinessMembershipControllerIntegrationTests {

    private static final String MEMBERS_URL = "/api/v1/businesses/members";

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
    void shouldAllowOwnerToListBusinessMembers() throws Exception {
        TestBusiness business = createTestBusiness("owner");

        mockMvc.perform(get(MEMBERS_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].role").value("OWNER"))
                .andExpect(jsonPath("$[0].email").value(business.email()));
    }

    @Test
    void shouldAllowAdminToListBusinessMembers() throws Exception {
        TestBusiness business = createMemberWithRole("admin", MembershipRole.ADMIN);

        mockMvc.perform(get(MEMBERS_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].role")
                        .value(containsInAnyOrder("OWNER", "ADMIN")));
    }

    @Test
    void shouldAllowEmployeeToListBusinessMembers() throws Exception {
        TestBusiness business = createMemberWithRole("employee", MembershipRole.EMPLOYEE);

        mockMvc.perform(get(MEMBERS_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].role")
                        .value(containsInAnyOrder("OWNER", "EMPLOYEE")));
    }

    @Test
    void shouldListOnlyMembersFromActiveBusiness() throws Exception {
        TestBusiness firstBusiness = createTestBusiness("first");
        createTestBusiness("second");

        mockMvc.perform(get(MEMBERS_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstBusiness.token())
                .header("X-Business-Id", firstBusiness.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value(firstBusiness.email()));
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {
        mockMvc.perform(get(MEMBERS_URL))
                .andExpect(status().isUnauthorized());
    }

    private TestBusiness createTestBusiness(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Membership Test User",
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

    @Test
void shouldAllowOwnerToAddExistingUserAsEmployee() throws Exception {
    TestBusiness business = createTestBusiness("add-owner");
    TestBusiness existingUser = createTestBusiness("existing-user");

    mockMvc.perform(post(MEMBERS_URL)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
            .header("X-Business-Id", business.businessId().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + existingUser.email() + "\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value(existingUser.email()))
            .andExpect(jsonPath("$.role").value("EMPLOYEE"))
            .andExpect(jsonPath("$.userId").isNumber());
}

@Test
void shouldAllowAdminToAddExistingUserAsEmployee() throws Exception {
    TestBusiness business = createMemberWithRole("add-admin", MembershipRole.ADMIN);
    TestBusiness existingUser = createTestBusiness("admin-existing-user");

    mockMvc.perform(post(MEMBERS_URL)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
            .header("X-Business-Id", business.businessId().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + existingUser.email() + "\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value(existingUser.email()))
            .andExpect(jsonPath("$.role").value("EMPLOYEE"));
}

@Test
void shouldRejectEmployeeWhenAddingBusinessMember() throws Exception {
    TestBusiness business = createMemberWithRole(
            "add-employee", MembershipRole.EMPLOYEE);
    TestBusiness existingUser = createTestBusiness("employee-existing-user");

    mockMvc.perform(post(MEMBERS_URL)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
            .header("X-Business-Id", business.businessId().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + existingUser.email() + "\"}"))
            .andExpect(status().isForbidden());
}

@Test
void shouldReturnNotFoundWhenAddingNonExistingUser() throws Exception {
    TestBusiness business = createTestBusiness("add-not-found");

    mockMvc.perform(post(MEMBERS_URL)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
            .header("X-Business-Id", business.businessId().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"unknown@bizpulse.local\"}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
}

@Test
void shouldReturnConflictWhenAddingExistingBusinessMember() throws Exception {
    TestBusiness business = createTestBusiness("add-duplicate");

    mockMvc.perform(post(MEMBERS_URL)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
            .header("X-Business-Id", business.businessId().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + business.email() + "\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("MEMBERSHIP_ALREADY_EXISTS"));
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
                new BusinessMembership(
                        registration.user(),
                        targetBusiness,
                        role));

        String token = createToken(
                registration.user().getId().toString(),
                registration.user().getName(),
                registration.user().getEmail());

        return new TestBusiness(
                business.businessId(),
                token,
                email);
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
