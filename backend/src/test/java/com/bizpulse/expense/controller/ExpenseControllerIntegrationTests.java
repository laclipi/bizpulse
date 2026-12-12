
package com.bizpulse.expense.controller;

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
import com.bizpulse.expense.repository.ExpenseCategoryRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseControllerIntegrationTests {

        private static final String EXPENSES_URL = "/api/v1/expenses";
        private static final String CATEGORIES_URL = "/api/v1/expense-categories";

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtEncoder jwtEncoder;

        @Autowired
        private RegistrationService registrationService;

        @Autowired
        private ExpenseCategoryRepository categoryRepository;

        @Test
        void shouldCreateExpense() throws Exception {
                TestBusiness business = createTestBusiness("create");

                mockMvc.perform(post(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validExpenseJson()))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.description").value("Alquiler del local"))
                                .andExpect(jsonPath("$.amount").value(850.50))
                                .andExpect(jsonPath("$.categoryCode").exists())
                                .andExpect(jsonPath("$.expenseDate").value("2026-12-09"));
        }

        @Test
        void shouldListExpensesFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("list");

                createExpense(business);

                mockMvc.perform(get(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].description").value("Alquiler del local"));
        }

        @Test
        void shouldReturnExpenseFromActiveBusiness() throws Exception {
                TestBusiness business = createTestBusiness("find");

                Long expenseId = createExpense(business);

                mockMvc.perform(get(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(expenseId))
                                .andExpect(jsonPath("$.amount").value(850.50));
        }

        @Test
        void shouldReturnNotFoundWhenExpenseDoesNotExist() throws Exception {
                TestBusiness business = createTestBusiness("missing");

                mockMvc.perform(get(EXPENSES_URL + "/999999")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldNotAllowAccessToExpenseFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("owner");
                TestBusiness secondBusiness = createTestBusiness("other");

                Long expenseId = createExpense(firstBusiness);

                mockMvc.perform(get(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldUpdateExpense() throws Exception {
                TestBusiness business = createTestBusiness("update");
                Long expenseId = createExpense(business);

                String updatedJson = """
                                {
                                    "categoryId": %d,
                                    "description": "Alquiler actualizado",
                                    "amount": 950.00,
                                    "expenseDate": "2026-12-10"
                                }
                                """.formatted(getCategoryId());

                mockMvc.perform(put(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedJson))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.description").value("Alquiler actualizado"))
                                .andExpect(jsonPath("$.amount").value(950.00))
                                .andExpect(jsonPath("$.expenseDate").value("2026-12-10"));
        }

        @Test
        void shouldRejectExpenseUpdateWithInvalidAmount() throws Exception {
                TestBusiness business = createTestBusiness("update-invalid");
                Long expenseId = createExpense(business);

                String invalidJson = """
                                {
                                    "categoryId": %d,
                                    "description": "Gasto inválido",
                                    "amount": 0,
                                    "expenseDate": "2026-12-09"
                                }
                                """.formatted(getCategoryId());

                mockMvc.perform(put(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        void shouldReturnNotFoundWhenUpdatingNonExistingExpense() throws Exception {
                TestBusiness business = createTestBusiness("update-missing");

                mockMvc.perform(put(EXPENSES_URL + "/999999")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validExpenseJson()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldNotAllowUpdatingExpenseFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("update-owner");
                TestBusiness secondBusiness = createTestBusiness("update-other");

                Long expenseId = createExpense(firstBusiness);

                mockMvc.perform(put(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validExpenseJson()))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldDeleteExpense() throws Exception {
                TestBusiness business = createTestBusiness("delete");
                Long expenseId = createExpense(business);

                mockMvc.perform(delete(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNoContent());

                mockMvc.perform(get(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isNotFound());
        }

        @Test
        void shouldNotAllowDeletingExpenseFromAnotherBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("delete-owner");
                TestBusiness secondBusiness = createTestBusiness("delete-other");

                Long expenseId = createExpense(firstBusiness);

                mockMvc.perform(delete(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString()))
                                .andExpect(status().isNotFound());

                mockMvc.perform(get(EXPENSES_URL + "/{expenseId}", expenseId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstBusiness.token())
                                .header("X-Business-Id", firstBusiness.businessId().toString()))
                                .andExpect(status().isOk());
        }

        @Test
        void shouldOnlyListExpensesFromActiveBusiness() throws Exception {
                TestBusiness firstBusiness = createTestBusiness("list-owner");
                TestBusiness secondBusiness = createTestBusiness("list-other");

                createExpense(firstBusiness);

                mockMvc.perform(get(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                                .header("X-Business-Id", secondBusiness.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void shouldListExpenseCategories() throws Exception {
                TestBusiness business = createTestBusiness("categories");

                mockMvc.perform(get(CATEGORIES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(6))
                                .andExpect(jsonPath("$[0].code").exists())
                                .andExpect(jsonPath("$[0].name").exists());
        }

        @Test
        void shouldRejectExpenseWithInvalidAmount() throws Exception {
                TestBusiness business = createTestBusiness("validation");

                String invalidJson = """
                                {
                                    "categoryId": %d,
                                    "description": "Gasto inválido",
                                    "amount": 0,
                                    "expenseDate": "2026-12-09"
                                }
                                """.formatted(getCategoryId());

                mockMvc.perform(post(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        void shouldReturnNotFoundWhenCategoryDoesNotExist() throws Exception {
                TestBusiness business = createTestBusiness("invalid-category");

                String invalidJson = """
                                {
                                    "categoryId": 999999,
                                    "description": "Gasto con categoría inexistente",
                                    "amount": 25.00,
                                    "expenseDate": "2026-12-09"
                                }
                                """;

                mockMvc.perform(post(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

        @Test
        void shouldRejectRequestWithoutAuthentication() throws Exception {
                mockMvc.perform(get(EXPENSES_URL))
                                .andExpect(status().isUnauthorized());
        }

        private TestBusiness createTestBusiness(String prefix) {
                String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

                var registration = registrationService.register(
                                "Expense Test User",
                                email,
                                "BizPulse123!",
                                "Empresa " + prefix);

                String token = createToken(
                                registration.user().getId().toString(),
                                registration.user().getName(),
                                registration.user().getEmail());

                return new TestBusiness(registration.business().getId(), token);
        }

        private Long createExpense(TestBusiness business) throws Exception {
                String response = mockMvc.perform(post(EXPENSES_URL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                                .header("X-Business-Id", business.businessId().toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validExpenseJson()))
                                .andExpect(status().isCreated())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                Number expenseIdValue = JsonPath.read(response, "$.id");
                return expenseIdValue.longValue();
        }

        private String validExpenseJson() {
                return """
                                {
                                    "categoryId": %d,
                                    "description": "Alquiler del local",
                                    "amount": 850.50,
                                    "expenseDate": "2026-12-09"
                                }
                                """.formatted(getCategoryId());
        }

        private Long getCategoryId() {
                return categoryRepository.findAllByOrderByNameAsc()
                                .get(0)
                                .getId();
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
