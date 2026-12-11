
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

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

    // F14.1 - Listar miembros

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

    // F14.2 - Añadir miembros existentes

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

    // F14.3 - Cambiar roles de miembros

    @Test
    void shouldAllowOwnerToPromoteEmployeeToAdmin() throws Exception {
        TestBusiness owner = createTestBusiness("role-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "role-employee",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void shouldAllowOwnerToDemoteAdminToEmployee() throws Exception {
        TestBusiness owner = createTestBusiness("role-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "role-admin",
                MembershipRole.ADMIN);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "EMPLOYEE"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }

    @Test
    void shouldRejectAdminWhenChangingMemberRole() throws Exception {
        TestBusiness admin = createMemberWithRole(
                "role-admin-actor",
                MembershipRole.ADMIN);

        Long membershipId = createMembershipInBusiness(
                admin,
                "role-admin-target",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                .header("X-Business-Id", admin.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeWhenChangingMemberRole() throws Exception {
        TestBusiness employee = createMemberWithRole(
                "role-employee-actor",
                MembershipRole.EMPLOYEE);

        Long membershipId = createMembershipInBusiness(
                employee,
                "role-employee-target",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + employee.token())
                .header("X-Business-Id", employee.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectAssigningOwnerRole() throws Exception {
        TestBusiness owner = createTestBusiness("role-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "role-target",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "OWNER"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRejectChangingExistingOwnerRole() throws Exception {
        TestBusiness owner = createTestBusiness("role-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "role-another-owner",
                MembershipRole.OWNER);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void shouldReturnNotFoundWhenChangingMemberFromAnotherBusiness() throws Exception {
        TestBusiness owner = createTestBusiness("role-owner-isolation");
        TestBusiness otherBusiness = createTestBusiness("role-other-business");

        Long membershipId = createMembershipInBusiness(
                otherBusiness,
                "role-other-member",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(patch(MEMBERS_URL + "/" + membershipId + "/role")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }


    // F14.4 - Eliminar miembros

    @Test
    void shouldAllowOwnerToRemoveEmployee() throws Exception {
        TestBusiness owner = createTestBusiness("remove-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "remove-employee",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString()))
                .andExpect(status().isNoContent());

        assertFalse(membershipRepository.existsById(membershipId));
    }

    @Test
    void shouldAllowOwnerToRemoveAdmin() throws Exception {
        TestBusiness owner = createTestBusiness("remove-admin-owner");

        Long membershipId = createMembershipInBusiness(
                owner,
                "remove-admin",
                MembershipRole.ADMIN);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString()))
                .andExpect(status().isNoContent());

        assertFalse(membershipRepository.existsById(membershipId));
    }

    @Test
    void shouldRejectAdminWhenRemovingBusinessMember() throws Exception {
        TestBusiness admin = createMemberWithRole(
                "remove-admin-actor",
                MembershipRole.ADMIN);

        Long membershipId = createMembershipInBusiness(
                admin,
                "remove-admin-target",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + admin.token())
                .header("X-Business-Id", admin.businessId().toString()))
                .andExpect(status().isForbidden());

        assertFalse(!membershipRepository.existsById(membershipId));
    }

    @Test
    void shouldRejectEmployeeWhenRemovingBusinessMember() throws Exception {
        TestBusiness employee = createMemberWithRole(
                "remove-employee-actor",
                MembershipRole.EMPLOYEE);

        Long membershipId = createMembershipInBusiness(
                employee,
                "remove-employee-target",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + employee.token())
                .header("X-Business-Id", employee.businessId().toString()))
                .andExpect(status().isForbidden());

        assertFalse(!membershipRepository.existsById(membershipId));
    }

    @Test
    void shouldRejectRemovingOwnerMembership() throws Exception {
        TestBusiness owner = createTestBusiness("remove-owner-protection");

        Long membershipId = createMembershipInBusiness(
                owner,
                "remove-another-owner",
                MembershipRole.OWNER);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        assertFalse(!membershipRepository.existsById(membershipId));
    }

    @Test
    void shouldReturnNotFoundWhenRemovingMemberFromAnotherBusiness() throws Exception {
        TestBusiness owner = createTestBusiness("remove-isolation-owner");
        TestBusiness otherBusiness = createTestBusiness("remove-other-business");

        Long membershipId = createMembershipInBusiness(
                otherBusiness,
                "remove-other-member",
                MembershipRole.EMPLOYEE);

        mockMvc.perform(delete(MEMBERS_URL + "/" + membershipId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + owner.token())
                .header("X-Business-Id", owner.businessId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

        assertFalse(!membershipRepository.existsById(membershipId));
    }


    // Métodos auxiliares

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
    private Long createMembershipInBusiness(
            TestBusiness business,
            String prefix,
            MembershipRole role) {

        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Additional Test User",
                email,
                "BizPulse123!",
                "Empresa adicional " + prefix);

        Business targetBusiness = businessRepository
                .findById(business.businessId())
                .orElseThrow(() -> new IllegalStateException("Test business not found"));

        BusinessMembership membership = membershipRepository.save(
                new BusinessMembership(registration.user(), targetBusiness, role));

        return membership.getId();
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
