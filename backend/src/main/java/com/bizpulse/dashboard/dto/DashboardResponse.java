package com.bizpulse.dashboard.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        LocalDate from,
        LocalDate to,
        DashboardSummaryResponse summary,
        List<DashboardDailyResponse> dailyData) {
}