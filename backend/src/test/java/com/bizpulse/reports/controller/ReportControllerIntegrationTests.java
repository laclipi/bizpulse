
package com.bizpulse.reports.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.auth.service.RegistrationService;
import com.bizpulse.expense.repository.ExpenseCategoryRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportControllerIntegrationTests {

    private static final String REPORTS_URL = "/api/v1/reports";
    private static final String SALES_URL = "/api/v1/sales";
    private static final String EXPENSES_URL = "/api/v1/expenses";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private ExpenseCategoryRepository categoryRepository;

    @Test
    void shouldReturnFinancialSummaryForSelectedPeriod() throws Exception {
        TestBusiness business = createTestBusiness("summary");

        createSale(business, "100.00", "2026-12-05");
        createSale(business, "50.00", "2026-12-09");
        createExpense(business, "30.00", "2026-12-07");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalRevenue").value(150.00))
                .andExpect(jsonPath("$.summary.totalExpenses").value(30.00))
                .andExpect(jsonPath("$.summary.netProfit").value(120.00))
                .andExpect(jsonPath("$.summary.averageTicket").value(75.00))
                .andExpect(jsonPath("$.summary.totalSales").value(2));
    }

    @Test
    void shouldIncludeMonthsWithoutMovementsInMonthlyData() throws Exception {
        TestBusiness business = createTestBusiness("monthly");

        createSale(business, "100.00", "2026-12-05");
        createExpense(business, "30.00", "2027-02-05");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2027-02-28")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyData.length()").value(3))
                .andExpect(jsonPath("$.monthlyData[0].month").value(12))
                .andExpect(jsonPath("$.monthlyData[0].revenue").value(100.00))
                .andExpect(jsonPath("$.monthlyData[1].month").value(1))
                .andExpect(jsonPath("$.monthlyData[1].revenue").value(0.00))
                .andExpect(jsonPath("$.monthlyData[1].expenses").value(0.00))
                .andExpect(jsonPath("$.monthlyData[2].month").value(2))
                .andExpect(jsonPath("$.monthlyData[2].expenses").value(30.00));
    }

    @Test
    void shouldExcludeCancelledSalesFromReport() throws Exception {
        TestBusiness business = createTestBusiness("cancelled");

        Long saleId = createSale(business, "100.00", "2026-12-05");

        mockMvc.perform(patch(SALES_URL + "/{saleId}/cancel", saleId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalRevenue").value(0.00))
                .andExpect(jsonPath("$.summary.totalSales").value(0))
                .andExpect(jsonPath("$.summary.averageTicket").value(0.00));
    }

    @Test
    void shouldReturnExpensesGroupedByCategory() throws Exception {
        TestBusiness business = createTestBusiness("categories");

        createExpense(business, "80.00", "2026-12-05");
        createExpense(business, "20.00", "2026-12-10");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expensesByCategory.length()").value(1))
                .andExpect(jsonPath("$.expensesByCategory[0].amount").value(100.00))
                .andExpect(jsonPath("$.expensesByCategory[0].percentage").value(100.00));
    }

    @Test
    void shouldFilterReportBySelectedDates() throws Exception {
        TestBusiness business = createTestBusiness("filter");

        createSale(business, "100.00", "2026-11-30");
        createSale(business, "200.00", "2026-12-05");
        createExpense(business, "40.00", "2026-12-05");
        createExpense(business, "60.00", "2026-12-15");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-10")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalRevenue").value(200.00))
                .andExpect(jsonPath("$.summary.totalExpenses").value(40.00))
                .andExpect(jsonPath("$.summary.netProfit").value(160.00))
                .andExpect(jsonPath("$.summary.totalSales").value(1));
    }

    @Test
    void shouldOnlyIncludeDataFromActiveBusiness() throws Exception {
        TestBusiness firstBusiness = createTestBusiness("owner");
        TestBusiness secondBusiness = createTestBusiness("other");

        createSale(firstBusiness, "500.00", "2026-12-05");
        createExpense(firstBusiness, "100.00", "2026-12-05");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondBusiness.token())
                .header("X-Business-Id", secondBusiness.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalRevenue").value(0.00))
                .andExpect(jsonPath("$.summary.totalExpenses").value(0.00))
                .andExpect(jsonPath("$.summary.totalSales").value(0))
                .andExpect(jsonPath("$.expensesByCategory.length()").value(0));
    }

    @Test
    void shouldRejectRequestWithOnlyOneDate() throws Exception {
        TestBusiness business = createTestBusiness("partial-date");

        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {
        mockMvc.perform(get(REPORTS_URL)
                .param("from", "2026-12-01")
                .param("to", "2026-12-31"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldExportReportAsCsv() throws Exception {
        TestBusiness business = createTestBusiness("csv");

        createSale(business, "150.00", "2026-12-05");
        createExpense(business, "30.00", "2026-12-07");

        mockMvc.perform(get(REPORTS_URL + "/export")
                .param("from", "2026-12-01")
                .param("to", "2026-12-31")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString()))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"bizpulse-reports.csv\""))
                .andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("text/csv")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Resumen financiero")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"Ingresos\",\"150.00\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"Gastos\",\"30.00\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Evolución mensual")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Gastos por categoría")));
    }

    private TestBusiness createTestBusiness(String prefix) {
        String email = prefix + "-" + UUID.randomUUID() + "@bizpulse.local";

        var registration = registrationService.register(
                "Reports Test User",
                email,
                "BizPulse123!",
                "Empresa " + prefix);

        String token = createToken(
                registration.user().getId().toString(),
                registration.user().getName(),
                registration.user().getEmail());

        return new TestBusiness(registration.business().getId(), token);
    }

    private Long createSale(
            TestBusiness business, String amount, String saleDate) throws Exception {

        String json = """
                {
                    "amount": %s,
                    "saleDate": "%s"
                }
                """.formatted(amount, saleDate);

        String response = mockMvc.perform(post(SALES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number saleIdValue = JsonPath.read(response, "$.id");
        return saleIdValue.longValue();
    }

    private void createExpense(
            TestBusiness business, String amount, String expenseDate) throws Exception {

        String json = """
                {
                    "categoryId": %d,
                    "description": "Gasto de prueba",
                    "amount": %s,
                    "expenseDate": "%s"
                }
                """.formatted(getCategoryId(), amount, expenseDate);

        mockMvc.perform(post(EXPENSES_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + business.token())
                .header("X-Business-Id", business.businessId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());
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
