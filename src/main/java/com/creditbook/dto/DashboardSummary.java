package com.creditbook.dto;
import java.math.BigDecimal;
public record DashboardSummary(
        BigDecimal totalPending,
        BigDecimal receivedThisMonth,
        long totalCustomers,
        long overdueCustomers) {
}
