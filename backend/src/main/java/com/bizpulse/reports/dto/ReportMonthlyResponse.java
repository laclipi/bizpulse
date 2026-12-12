package com.bizpulse.reports.dto;

import java.math.BigDecimal;

public record ReportMonthlyResponse(
        int year,
        int month,
        BigDecimal revenue,
        BigDecimal expenses,
        BigDecimal netProfit,
        long totalSales) {
}