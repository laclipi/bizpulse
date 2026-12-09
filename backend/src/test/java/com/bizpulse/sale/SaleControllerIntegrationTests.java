
package com.bizpulse.sale;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.auth.service.RegistrationService;
import com.jayway.jsonpath.JsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SaleControllerIntegrationTests {

    private static final String SALES_URL = "/api/v1/sales";
    private static final String CUSTOMERS_URL = "/api/v1/customers";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private RegistrationService registrationService;

    @Test
    void shouldCreateSaleWithCustomer() throws Exception {
        TestBusiness business = createTestBusiness("create");

        Long customerId = createCustomer(business);

        mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validSaleJson(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerName").value("Laura García"))
                .andExpect(jsonPath("$.amount").value(150.50))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldCreateSaleWithoutCustomer() throws Exception {
        TestBusiness business = createTestBusiness("without-customer");

        mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validSaleJson(null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").doesNotExist())
                .andExpect(jsonPath("$.customerName").doesNotExist())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldListSalesFromActiveBusiness() throws Exception {
        TestBusiness business = createTestBusiness("list");

        createSale(business, null);

        mockMvc.perform(get(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].amount").value(150.50));
    }

    @Test
    void shouldReturnSaleFromActiveBusiness() throws Exception {
        TestBusiness business = createTestBusiness("find");

        Long saleId = createSale(business, null);

        mockMvc.perform(get(SALES_URL + "/{saleId}", saleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saleId))
                .andExpect(jsonPath("$.amount").value(150.50));
    }

    @Test
    void shouldReturnNotFoundWhenSaleDoesNotExist() throws Exception {
        TestBusiness business = createTestBusiness("missing");

        mockMvc.perform(get(SALES_URL + "/999999")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldNotAllowAccessToSaleFromAnotherBusiness() throws Exception {
        TestBusiness firstBusiness = createTestBusiness("first");
        TestBusiness secondBusiness = createTestBusiness("second");

        Long saleId = createSale(firstBusiness, null);

        mockMvc.perform(get(SALES_URL + "/{saleId}", saleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                .header("X-Business-Id", secondBusiness.businessId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldCancelSaleFromActiveBusiness() throws Exception {
        TestBusiness business = createTestBusiness("cancel");

        Long saleId = createSale(business, null);

        mockMvc.perform(patch(SALES_URL + "/{saleId}/cancel", saleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saleId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldNotAllowCancelSaleFromAnotherBusiness() throws Exception {
        TestBusiness firstBusiness = createTestBusiness("cancel-owner");
        TestBusiness secondBusiness = createTestBusiness("cancel-other");

        Long saleId = createSale(firstBusiness, null);

        mockMvc.perform(patch(SALES_URL + "/{saleId}/cancel", saleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                .header("X-Business-Id", secondBusiness.businessId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldNotAllowCustomerFromAnotherBusiness() throws Exception {
        TestBusiness firstBusiness = createTestBusiness("customer-owner");
        TestBusiness secondBusiness = createTestBusiness("sale-owner");

        Long customerId = createCustomer(firstBusiness);

        mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                .header("X-Business-Id", secondBusiness.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validSaleJson(customerId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void shouldRejectSaleWithInvalidAmount() throws Exception {
        TestBusiness business = createTestBusiness("validation");

        String invalidJson = """
                {
                    "amount": 0,
                    "saleDate": "2026-12-09"
                }
                """;

        mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {
        mockMvc.perform(get(SALES_URL))
                .andExpect(status().isUnauthorized());
    }

    private TestBusiness createTestBusiness(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Sales Test User",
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

    private Long createCustomer(TestBusiness business) throws Exception {
        String response = mockMvc.perform(post(CUSTOMERS_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Laura",
                            "surname": "García"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number customerIdValue = JsonPath.read(response, "$.id");
        return customerIdValue.longValue();
    }

    private Long createSale(TestBusiness business, Long customerId) throws Exception {
        String response = mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validSaleJson(customerId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number saleIdValue = JsonPath.read(response, "$.id");
        return saleIdValue.longValue();
    }

    private String validSaleJson(Long customerId) {
        String customerField = customerId == null
                ? ""
                : "\"customerId\": " + customerId + ",";

        return """
                {
                    %s
                    "amount": 150.50,
                    "saleDate": "2026-12-09"
                }
                """.formatted(customerField);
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
