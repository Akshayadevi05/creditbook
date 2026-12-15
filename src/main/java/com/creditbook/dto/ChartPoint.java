
package com.creditbook.dto;

import java.math.BigDecimal;

public record ChartPoint(
        String month,
        BigDecimal credit,
        BigDecimal payment
) {
}
