package com.creditbook.dto;
import com.creditbook.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
public record TransactionRequest(
        @NotNull(message = "customerId is required") Long customerId,
        @NotNull(message = "branchId is required") Long branchId,
        @NotNull(message = "type is required") TransactionType type,
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0") BigDecimal amount,
        LocalDate txnDate,
        LocalDate dueDate,
        String note) {

        }