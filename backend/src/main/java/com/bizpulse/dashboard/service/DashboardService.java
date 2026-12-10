
package com.bizpulse.dashboard.service;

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

import com.bizpulse.customer.repository.CustomerRepository;
import com.bizpulse.dashboard.dto.DashboardDailyResponse;
import com.bizpulse.dashboard.dto.DashboardResponse;
import com.bizpulse.dashboard.dto.DashboardSummaryResponse;
import com.bizpulse.expense.repository.ExpenseRepository;
import com.bizpulse.sale.SaleStatus;
import com.bizpulse.sale.repository.SaleRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class DashboardService {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;
    private final CustomerRepository customerRepository;

    public DashboardService(
            SaleRepository saleRepository,
            ExpenseRepository expenseRepository,
            CustomerRepository customerRepository) {
        this.saleRepository = saleRepository;
        this.expenseRepository = expenseRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(LocalDate from, LocalDate to) {
        Long businessId = getActiveBusinessId();

        // Si no se indican fechas, utilizamos el mes natural actual.
        if (from == null && to == null) {
            YearMonth currentMonth = YearMonth.now();
            from = currentMonth.atDay(1);
            to = currentMonth.atEndOfMonth();
        }

        // Exigimos ambas fechas para evitar periodos ambiguos.
        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Both 'from' and 'to' dates must be provided");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "'from' date must be before or equal to 'to' date");
        }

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

        long totalCustomers = customerRepository.countByBusinessId(businessId);

        DashboardSummaryResponse summary = new DashboardSummaryResponse(
                totalRevenue,
                totalExpenses,
                netProfit,
                averageTicket,
                totalSales,
                totalCustomers);

        List<DashboardDailyResponse> dailyData = buildDailyData(
                businessId, from, to);

        return new DashboardResponse(from, to, summary, dailyData);
    }

    private List<DashboardDailyResponse> buildDailyData(
            Long businessId, LocalDate from, LocalDate to) {

        Map<LocalDate, BigDecimal> revenueByDate = new HashMap<>();

        for (Object[] row : saleRepository.sumCompletedSalesByDate(
                businessId, SaleStatus.COMPLETED, from, to)) {
            revenueByDate.put((LocalDate) row[0], (BigDecimal) row[1]);
        }

        Map<LocalDate, BigDecimal> expensesByDate = new HashMap<>();

        for (Object[] row : expenseRepository.sumExpensesByDate(
                businessId, from, to)) {
            expensesByDate.put((LocalDate) row[0], (BigDecimal) row[1]);
        }

        List<DashboardDailyResponse> dailyData = new ArrayList<>();

        // Generamos todos los días del periodo, incluso sin movimientos.
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            BigDecimal revenue = revenueByDate.getOrDefault(date, ZERO);
            BigDecimal expenses = expensesByDate.getOrDefault(date, ZERO);
            BigDecimal profit = revenue.subtract(expenses);

            dailyData.add(new DashboardDailyResponse(
                    date, revenue, expenses, profit));
        }

        return dailyData;
    }

    private Long getActiveBusinessId() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            throw new IllegalStateException("No active business context");
        }

        return context.businessId();
    }
}
