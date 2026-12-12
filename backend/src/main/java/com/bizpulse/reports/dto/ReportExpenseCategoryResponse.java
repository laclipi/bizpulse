package com.bizpulse.reports.dto;

import java.math.BigDecimal;

public record ReportExpenseCategoryResponse(
        String category,
        BigDecimal amount,
        BigDecimal percentage) {
}