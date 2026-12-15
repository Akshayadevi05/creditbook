package com.creditbook.service;
import java.math.BigDecimal;
public final class MoneyUtil {
    private MoneyUtil() {
    }
    public static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}