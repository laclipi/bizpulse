
package com.bizpulse.reports.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.expense.repository.ExpenseRepository;
import com.bizpulse.reports.dto.ReportExpenseCategoryResponse;
import com.bizpulse.reports.dto.ReportMonthlyResponse;
import com.bizpulse.reports.dto.ReportResponse;
import com.bizpulse.reports.dto.ReportSummaryResponse;
import com.bizpulse.sale.SaleStatus;
import com.bizpulse.sale.repository.SaleRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class ReportService {

        private static final BigDecimal ZERO = new BigDecimal("0.00");

        private final SaleRepository saleRepository;
        private final ExpenseRepository expenseRepository;

        public ReportService(
                        SaleRepository saleRepository,
                        ExpenseRepository expenseRepository) {
                this.saleRepository = saleRepository;
                this.expenseRepository = expenseRepository;
        }

        @Transactional(readOnly = true)
        public ReportResponse getReport(LocalDate from, LocalDate to) {
                Long businessId = getActiveBusinessId();

                validateDates(from, to);

                BigDecimal totalRevenue = saleRepository.sumCompletedSales(
                                businessId, SaleStatus.COMPLETED, from, to);

                long totalSales = saleRepository.countCompletedSales(
                                businessId, SaleStatus.COMPLETED, from, to);

                BigDecimal totalExpenses = expenseRepository.sumExpenses(
                                businessId, from, to);

                BigDecimal netProfit = totalRevenue.subtract(totalExpenses);

                BigDecimal averageTicket = totalSales == 0
                                ? ZERO
                                : totalRevenue.divide(
                                                BigDecimal.valueOf(totalSales),
                                                2,
                                                RoundingMode.HALF_UP);

                ReportSummaryResponse summary = new ReportSummaryResponse(
                                totalRevenue,
                                totalExpenses,
                                netProfit,
                                averageTicket,
                                totalSales);

                List<ReportMonthlyResponse> monthlyData = buildMonthlyData(businessId, from, to);

                List<ReportExpenseCategoryResponse> expensesByCategory = buildExpensesByCategory(businessId, from, to,
                                totalExpenses);

                return new ReportResponse(
                                from, to, summary, monthlyData, expensesByCategory);
        }

        private List<ReportMonthlyResponse> buildMonthlyData(
                        Long businessId, LocalDate from, LocalDate to) {

                Map<YearMonth, BigDecimal> revenueByMonth = new HashMap<>();
                Map<YearMonth, Long> salesCountByMonth = new HashMap<>();

                for (Object[] row : saleRepository.summarizeCompletedSalesByMonth(
                                businessId, SaleStatus.COMPLETED, from, to)) {

                        YearMonth month = YearMonth.of(
                                        ((Number) row[0]).intValue(),
                                        ((Number) row[1]).intValue());

                        revenueByMonth.put(month, (BigDecimal) row[2]);
                        salesCountByMonth.put(month, ((Number) row[3]).longValue());
                }

                Map<YearMonth, BigDecimal> expensesByMonth = new HashMap<>();

                for (Object[] row : expenseRepository.summarizeExpensesByMonth(
                                businessId, from, to)) {

                        YearMonth month = YearMonth.of(
                                        ((Number) row[0]).intValue(),
                                        ((Number) row[1]).intValue());

                        expensesByMonth.put(month, (BigDecimal) row[2]);
                }

                List<ReportMonthlyResponse> monthlyData = new ArrayList<>();

                YearMonth current = YearMonth.from(from);
                YearMonth last = YearMonth.from(to);

                while (!current.isAfter(last)) {
                        BigDecimal revenue = revenueByMonth.getOrDefault(current, ZERO);
                        BigDecimal expenses = expensesByMonth.getOrDefault(current, ZERO);
                        long sales = salesCountByMonth.getOrDefault(current, 0L);

                        monthlyData.add(new ReportMonthlyResponse(
                                        current.getYear(),
                                        current.getMonthValue(),
                                        revenue,
                                        expenses,
                                        revenue.subtract(expenses),
                                        sales));

                        current = current.plusMonths(1);
                }

                return monthlyData;
        }

        private List<ReportExpenseCategoryResponse> buildExpensesByCategory(
                        Long businessId,
                        LocalDate from,
                        LocalDate to,
                        BigDecimal totalExpenses) {

                List<ReportExpenseCategoryResponse> result = new ArrayList<>();

                for (Object[] row : expenseRepository.sumExpensesByCategory(
                                businessId, from, to)) {

                        String category = (String) row[0];
                        BigDecimal amount = (BigDecimal) row[1];

                        BigDecimal percentage = totalExpenses.compareTo(BigDecimal.ZERO) == 0
                                        ? ZERO
                                        : amount.multiply(BigDecimal.valueOf(100))
                                                        .divide(totalExpenses, 2, RoundingMode.HALF_UP);

                        result.add(new ReportExpenseCategoryResponse(
                                        category, amount, percentage));
                }

                return result;
        }

        @Transactional(readOnly = true)
        public String exportCsv(LocalDate from, LocalDate to) {
                ReportResponse report = getReport(from, to);

                StringBuilder csv = new StringBuilder();

                // Resumen financiero
                appendCsvRow(csv, "Resumen financiero");
                appendCsvRow(csv, "Indicador", "Valor");
                appendCsvRow(csv, "Ingresos", report.summary().totalRevenue().toPlainString());
                appendCsvRow(csv, "Gastos", report.summary().totalExpenses().toPlainString());
                appendCsvRow(csv, "Beneficio neto", report.summary().netProfit().toPlainString());
                appendCsvRow(csv, "Ticket medio", report.summary().averageTicket().toPlainString());
                appendCsvRow(csv, "Ventas completadas", String.valueOf(report.summary().totalSales()));

                csv.append("\n");

                // Evolución mensual
                appendCsvRow(csv, "Evolución mensual");
                appendCsvRow(csv, "Año", "Mes", "Ingresos", "Gastos", "Beneficio neto", "Ventas");

                for (var month : report.monthlyData()) {
                        appendCsvRow(csv,
                                        String.valueOf(month.year()),
                                        String.valueOf(month.month()),
                                        month.revenue().toPlainString(),
                                        month.expenses().toPlainString(),
                                        month.netProfit().toPlainString(),
                                        String.valueOf(month.totalSales()));
                }

                csv.append("\n");

                // Gastos por categoría
                appendCsvRow(csv, "Gastos por categoría");
                appendCsvRow(csv, "Categoría", "Importe", "Porcentaje");

                for (var category : report.expensesByCategory()) {
                        String safeCategory = category.category();

                        if (safeCategory != null && safeCategory.matches("^[=+@\\-\\t\\r].*")) {
                                safeCategory = "'" + safeCategory;
                        }

                        appendCsvRow(csv,
                                        safeCategory,
                                        category.amount().toPlainString(),
                                        category.percentage().toPlainString());
                }

                return csv.toString();
        }

        private void appendCsvRow(StringBuilder csv, String... values) {
                for (int i = 0; i < values.length; i++) {
                        if (i > 0) {
                                csv.append(',');
                        }

                        String value = values[i] == null ? "" : values[i];

                        csv.append('"')
                                        .append(value.replace("\"", "\"\""))
                                        .append('"');
                }

                csv.append("\r\n");
        }

        private void validateDates(LocalDate from, LocalDate to) {
                if (from == null || to == null) {
                        throw new IllegalArgumentException(
                                        "Both 'from' and 'to' dates must be provided");
                }

                if (from.isAfter(to)) {
                        throw new IllegalArgumentException(
                                        "'from' date must be before or equal to 'to' date");
                }
        }

        private Long getActiveBusinessId() {
                BusinessContext.BusinessContextData context = BusinessContext.get();

                if (context == null) {
                        throw new IllegalStateException("No active business context");
                }

                return context.businessId();
        }
}
