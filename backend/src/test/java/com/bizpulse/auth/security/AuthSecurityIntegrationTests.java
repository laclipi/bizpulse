
package com.bizpulse.auth.security;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.auth.service.RegistrationService;
import com.bizpulse.membership.BusinessMembership;
import com.bizpulse.membership.MembershipRole;
import com.bizpulse.membership.repository.BusinessMembershipRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthSecurityIntegrationTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtEncoder jwtEncoder;

        @Autowired
        private RegistrationService registrationService;

        @Autowired
        private BusinessMembershipRepository membershipRepository;

        @Test
        void shouldRejectRequestWithoutToken() throws Exception {
                mockMvc.perform(get("/api/v1/auth/me"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(get("/api/v1/auth/me/businesses"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(get("/api/v1/businesses/1"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldAcceptRequestWithValidToken() throws Exception {
                String token = createToken(
                                "9", "BizPulse Test", "test@bizpulse.local");

                mockMvc.perform(get("/api/v1/auth/me")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.userId").value(9))
                                .andExpect(jsonPath("$.name").value("BizPulse Test"))
                                .andExpect(jsonPath("$.email").value("test@bizpulse.local"));
        }

        @Test
        void shouldReturnBusinessesForAuthenticatedUser() throws Exception {
                String email = "business-test-" + UUID.randomUUID() + "@bizpulse.local";

                var registration = registrationService.register(
                                "Business Test",
                                email,
                                "BizPulse123!",
                                "Empresa de Prueba");

                String token = createToken(
                                registration.user().getId().toString(),
                                registration.user().getName(),
                                registration.user().getEmail());

                mockMvc.perform(get("/api/v1/auth/me/businesses")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].businessId")
                                                .value(registration.business().getId().intValue()))
                                .andExpect(jsonPath("$[0].businessName").value("Empresa de Prueba"))
                                .andExpect(jsonPath("$[0].role").value("OWNER"));
        }

        @Test
        void shouldRejectAuthenticatedRequestWithoutActiveBusiness() throws Exception {
                String email = "no-header-" + UUID.randomUUID() + "@bizpulse.local";

                var registration = registrationService.register(
                                "Test User",
                                email,
                                "BizPulse123!",
                                "Empresa de Prueba");

                String token = createToken(
                                registration.user().getId().toString(),
                                registration.user().getName(),
                                registration.user().getEmail());

                mockMvc.perform(get("/api/v1/businesses/{businessId}",
                                registration.business().getId())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void shouldRejectActiveBusinessThatDoesNotBelongToUser() throws Exception {
                String firstEmail = "member-" + UUID.randomUUID() + "@bizpulse.local";
                String secondEmail = "outsider-" + UUID.randomUUID() + "@bizpulse.local";

                var firstRegistration = registrationService.register(
                                "First User",
                                firstEmail,
                                "BizPulse123!",
                                "Primera Empresa");

                var secondRegistration = registrationService.register(
                                "Second User",
                                secondEmail,
                                "BizPulse123!",
                                "Segunda Empresa");

                String token = createToken(
                                firstRegistration.user().getId().toString(),
                                firstRegistration.user().getName(),
                                firstRegistration.user().getEmail());

                mockMvc.perform(get("/api/v1/businesses/{businessId}",
                                secondRegistration.business().getId())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header("X-Business-Id", secondRegistration.business().getId().toString()))
                                .andExpect(status().isForbidden());
        }

        @Test
        void shouldAllowOwnerToAccessOwnBusiness() throws Exception {
                String email = "owner-" + UUID.randomUUID() + "@bizpulse.local";

                var registration = registrationService.register(
                                "Business Owner",
                                email,
                                "BizPulse123!",
                                "Mi Empresa");

                String token = createToken(
                                registration.user().getId().toString(),
                                registration.user().getName(),
                                registration.user().getEmail());

                mockMvc.perform(get("/api/v1/businesses/{businessId}",
                                registration.business().getId())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header("X-Business-Id", registration.business().getId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.businessId")
                                                .value(registration.business().getId().intValue()))
                                .andExpect(jsonPath("$.businessName").value("Mi Empresa"));
        }

        @Test
        void shouldForbidUserFromAccessingAnotherBusiness() throws Exception {
                String firstEmail = "first-" + UUID.randomUUID() + "@bizpulse.local";
                String secondEmail = "second-" + UUID.randomUUID() + "@bizpulse.local";

                // Creamos dos usuarios independientes, cada uno con su propia empresa.
                var firstRegistration = registrationService.register(
                                "First User",
                                firstEmail,
                                "BizPulse123!",
                                "Primera Empresa");

                var secondRegistration = registrationService.register(
                                "Second User",
                                secondEmail,
                                "BizPulse123!",
                                "Segunda Empresa");

                // El token pertenece al primer usuario, pero solicitamos la segunda empresa.
                String token = createToken(
                                firstRegistration.user().getId().toString(),
                                firstRegistration.user().getName(),
                                firstRegistration.user().getEmail());

                mockMvc.perform(get("/api/v1/businesses/{businessId}",
                                secondRegistration.business().getId())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header("X-Business-Id", secondRegistration.business().getId().toString()))
                                .andExpect(status().isForbidden());
        }

        @Test
        void shouldRejectRequestWithTamperedToken() throws Exception {
                String validToken = createToken(
                                "9", "BizPulse Test", "test@bizpulse.local");

                // Alteramos el primer carácter de la firma del JWT.
                String[] parts = validToken.split("\\.");
                String alteredSignature = (parts[2].charAt(0) == 'A' ? "B" : "A")
                                + parts[2].substring(1);

                String tamperedToken = parts[0] + "." + parts[1] + "." + alteredSignature;

                mockMvc.perform(get("/api/v1/auth/me")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tamperedToken))
                                .andExpect(status().isUnauthorized());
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

        @Test
        void shouldForbidAccessWhenUrlBusinessDiffersFromActiveBusiness() throws Exception {
                String firstEmail = "active-" + UUID.randomUUID() + "@bizpulse.local";
                String secondEmail = "other-" + UUID.randomUUID() + "@bizpulse.local";

                var firstRegistration = registrationService.register(
                                "First User",
                                firstEmail,
                                "BizPulse123!",
                                "Primera Empresa");

                var secondRegistration = registrationService.register(
                                "Second User",
                                secondEmail,
                                "BizPulse123!",
                                "Segunda Empresa");

                // El primer usuario también pertenece a la segunda empresa.
                membershipRepository.save(new BusinessMembership(
                                firstRegistration.user(),
                                secondRegistration.business(),
                                MembershipRole.EMPLOYEE));

                String token = createToken(
                                firstRegistration.user().getId().toString(),
                                firstRegistration.user().getName(),
                                firstRegistration.user().getEmail());

                // Empresa activa: primera. Empresa solicitada en URL: segunda.
                mockMvc.perform(get("/api/v1/businesses/{businessId}",
                                secondRegistration.business().getId())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header("X-Business-Id", firstRegistration.business().getId().toString()))
                                .andExpect(status().isForbidden());
        }
}
