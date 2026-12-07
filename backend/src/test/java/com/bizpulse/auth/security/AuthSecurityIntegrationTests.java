
package com.bizpulse.auth.security;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityIntegrationTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtEncoder jwtEncoder;

        @Test
        void shouldRejectRequestWithoutToken() throws Exception {
                mockMvc.perform(get("/api/v1/auth/me"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldAcceptRequestWithValidToken() throws Exception {
                Instant now = Instant.now();

                JwtClaimsSet claims = JwtClaimsSet.builder()
                                .issuer("bizpulse-api")
                                .issuedAt(now)
                                .expiresAt(now.plusSeconds(900))
                                .subject("9")
                                .claim("name", "BizPulse Test")
                                .claim("email", "test@bizpulse.local")
                                .build();

                String token = jwtEncoder.encode(
                                JwtEncoderParameters.from(
                                                JwsHeader.with(MacAlgorithm.HS256).build(),
                                                claims))
                                .getTokenValue();

                mockMvc.perform(get("/api/v1/auth/me")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.userId").value(9))
                                .andExpect(jsonPath("$.name").value("BizPulse Test"))
                                .andExpect(jsonPath("$.email").value("test@bizpulse.local"));
        }

        @Test
        void shouldRejectRequestWithTamperedToken() throws Exception {
                Instant now = Instant.now();

                JwtClaimsSet claims = JwtClaimsSet.builder()
                                .issuer("bizpulse-api")
                                .issuedAt(now)
                                .expiresAt(now.plusSeconds(900))
                                .subject("9")
                                .claim("name", "BizPulse Test")
                                .claim("email", "test@bizpulse.local")
                                .build();

                String validToken = jwtEncoder.encode(
                                JwtEncoderParameters.from(
                                                JwsHeader.with(MacAlgorithm.HS256).build(),
                                                claims))
                                .getTokenValue();

                // Alteramos el primer carácter de la firma del JWT.
                String[] parts = validToken.split("\\.");
                String alteredSignature = (parts[2].charAt(0) == 'A' ? "B" : "A")
                                + parts[2].substring(1);

                String tamperedToken = parts[0] + "." + parts[1] + "." + alteredSignature;

                mockMvc.perform(get("/api/v1/auth/me")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tamperedToken))
                                .andExpect(status().isUnauthorized());
        }
}
