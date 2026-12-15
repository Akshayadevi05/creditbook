
package com.creditbook.dto;

import java.math.BigDecimal;

public record ReportRow(
        Long customerId,
        String customerName,
        BigDecimal credit,
        BigDecimal fine,
        BigDecimal paid,
        BigDecimal waived,
        BigDecimal balance
) {
}
