
package com.bizpulse.customer.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.auth.service.RegistrationService;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerControllerIntegrationTests {

        private static final String CUSTOMERS_URL = "/api/v1/customers";

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtEncoder jwtEncoder;

        @Autowired
        private RegistrationService registrationService;

        @Test
        void shouldCreateCustomerForActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("create");

                mockMvc.perform(post(CUSTOMERS_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCustomerJson()))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.businessId").value(business.businessId()))
                                .andExpect(jsonPath("$.name").value("Laura"))
                                .andExpect(jsonPath("$.surname").value("García"))
                                .andExpect(jsonPath("$.email").value("laura@example.com"));
        }

        @Test
        void shouldListOnlyCustomersFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("list");

                createCustomer(business);

                mockMvc.perform(get(CUSTOMERS_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].businessId").value(business.businessId()))
                                .andExpect(jsonPath("$[0].name").value("Laura"));
        }

        @Test
        void shouldReturnCustomerFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("find");

                String response = createCustomer(business);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                mockMvc.perform(get(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(customerId))
                                .andExpect(jsonPath("$.businessId").value(business.businessId()))
                                .andExpect(jsonPath("$.name").value("Laura"));
        }

        @Test
        void shouldReturnEmptyListWhenBusinessHasNoCustomers() throws Exception {
                TestBusiness business = createTestBusiness("empty");

                mockMvc.perform(get(CUSTOMERS_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void shouldReturnNotFoundWhenCustomerDoesNotExist() throws Exception {
                TestBusiness business = createTestBusiness("missing");

                mockMvc.perform(get(CUSTOMERS_URL + "/999999")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldNotAllowAccessToCustomerFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("first");
                TestBusiness secondBusiness = createTestBusiness("second");

                // Creamos el cliente en la primera empresa.
                String response = createCustomer(firstBusiness);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                // La segunda empresa intenta consultar el mismo cliente.
                mockMvc.perform(get(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldRejectCustomerWithInvalidEmail() throws Exception {
                TestBusiness business = createTestBusiness("validation");

                String invalidJson = """
                                {
                                    "name": "Laura",
                                    "email": "not-an-email"
                                }
                                """;

                mockMvc.perform(post(CUSTOMERS_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        void shouldRejectRequestWithoutAuthentication() throws Exception {
                mockMvc.perform(get(CUSTOMERS_URL))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        void shouldUpdateCustomerFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("update");

                String response = createCustomer(business);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                String updatedCustomerJson = """
                                {
                                    "name": "Laura María",
                                    "surname": "García",
                                    "email": "laura.updated@example.com",
                                    "phone": "611223344",
                                    "address": "Madrid",
                                    "taxId": "12345678Z",
                                    "notes": "Datos actualizados"
                                }
                                """;

                mockMvc.perform(put(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedCustomerJson))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(customerId))
                                .andExpect(jsonPath("$.name").value("Laura María"))
                                .andExpect(jsonPath("$.email").value("laura.updated@example.com"))
                                .andExpect(jsonPath("$.phone").value("611223344"))
                                .andExpect(jsonPath("$.address").value("Madrid"));
        }

        @Test
        void shouldNotAllowUpdatingCustomerFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("update-first");
                TestBusiness secondBusiness = createTestBusiness("update-second");

                String response = createCustomer(firstBusiness);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                String updatedCustomerJson = """
                                {
                                    "name": "Modified",
                                    "email": "modified@example.com"
                                }
                                """;

                mockMvc.perform(put(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedCustomerJson))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldDeleteCustomerFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("delete");

                String response = createCustomer(business);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                mockMvc.perform(delete(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNoContent());

                mockMvc.perform(get(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNotFound());
        }

        @Test
        void shouldNotAllowDeletingCustomerFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("delete-first");
                TestBusiness secondBusiness = createTestBusiness("delete-second");

                String response = createCustomer(firstBusiness);
                Number customerIdValue = JsonPath.read(response, "$.id");
                Long customerId = customerIdValue.longValue();

                mockMvc.perform(delete(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

                // El cliente debe seguir existiendo en su empresa original.
                mockMvc.perform(get(CUSTOMERS_URL + "/{customerId}", customerId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstBusiness.token())
                                .header("X-Business-Id", firstBusiness.businessId().toString()))
                                .andExpect(status().isOk());
        }

        @Test
        void shouldReturnNotFoundWhenUpdatingNonExistingCustomer() throws Exception {
                TestBusiness business = createTestBusiness("update-missing");

                String updatedCustomerJson = """
                                {
                                    "name": "Laura"
                                }
                                """;

                mockMvc.perform(put(CUSTOMERS_URL + "/999999", 999999L)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedCustomerJson))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        private TestBusiness createTestBusiness(String prefix) {
                String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

                var registration = registrationService.register(
                                "Customer Test User",
                                email,
                                "BizPulse123!",
                                "Empresa " + prefix);

                String token = createToken(
                                registration.user().getId().toString(),
                                registration.user().getName(),
                                registration.user().getEmail());

                return new TestBusiness(
                                registration.business().getId(),
                                token);
        }

        private String createCustomer(TestBusiness business) throws Exception {
                return mockMvc.perform(post(CUSTOMERS_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCustomerJson()))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();
        }

        private String validCustomerJson() {
                return """
                                {
                                    "name": "Laura",
                                    "surname": "García",
                                    "email": "laura@example.com",
                                    "phone": "600123456",
                                    "address": "Barcelona",
                                    "taxId": "12345678Z",
                                    "notes": "Cliente de prueba"
                                }
                                """;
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
