package com.bizpulse.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DashboardDailyResponse(
        LocalDate date,
        BigDecimal revenue,
        BigDecimal expenses,
        BigDecimal profit) {
}