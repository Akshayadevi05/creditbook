package com.creditbook.dto;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
public record TransactionResponse(
        Long id,
        Long customerId,
        String customerName,
        Long branchId,
        String branchName,
        TransactionType type,
        BigDecimal amount,
        LocalDate txnDate,
        LocalDate dueDate,
        String note) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getCustomer().getId(),
                t.getCustomer().getName(),
                t.getBranch().getId(),
                t.getBranch().getName(),
                t.getType(),
                t.getAmount(),
                t.getTxnDate(),
                t.getDueDate(),
                t.getNote());
    }
}
