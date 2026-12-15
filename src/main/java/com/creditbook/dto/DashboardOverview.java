
package com.creditbook.dto;

import java.util.List;

public record DashboardOverview(
        long finesToday,
        List<ChartPoint> chart,
        List<TransactionResponse> recent
) {
}
