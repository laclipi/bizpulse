package com.bizpulse.reports.dto;

import java.time.LocalDate;
import java.util.List;

public record ReportResponse(
        LocalDate from,
        LocalDate to,
        ReportSummaryResponse summary,
        List<ReportMonthlyResponse> monthlyData,
        List<ReportExpenseCategoryResponse> expensesByCategory) {
}