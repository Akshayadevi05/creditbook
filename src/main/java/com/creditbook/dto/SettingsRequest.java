
package com.creditbook.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SettingsRequest(

        @NotBlank(message = "Shop name is required")
        String shopName,

        @NotNull(message = "Fine amount is required")
        @DecimalMin(value = "0", message = "Fine amount cannot be negative")
        BigDecimal fineAmount,

        @NotNull(message = "Grace days is required")
        @Min(value = 0, message = "Grace days cannot be negative")
        Integer graceDays,

        @NotNull(message = "Default credit days is required")
        @Min(value = 1, message = "Default credit days must be at least 1")
        Integer defaultCreditDays

) {
}
