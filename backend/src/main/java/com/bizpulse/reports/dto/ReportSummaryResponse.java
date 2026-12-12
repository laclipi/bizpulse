package com.bizpulse.reports.dto;

import java.math.BigDecimal;

public record ReportSummaryResponse(
        BigDecimal totalRevenue,
        BigDecimal totalExpenses,
        BigDecimal netProfit,
        BigDecimal averageTicket,
        long totalSales) {
}