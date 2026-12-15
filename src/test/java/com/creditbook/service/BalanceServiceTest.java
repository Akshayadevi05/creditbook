
package com.creditbook.service;

import com.creditbook.entity.CustomerStatus;
import com.creditbook.entity.TransactionType;
import com.creditbook.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {

    @Mock
    private TransactionRepository txRepo;

    @InjectMocks
    private BalanceService balanceService;

    private void stubTotals(String added, String reduced) {
        when(txRepo.sumByCustomerAndTypes(1L, BalanceService.ADDS))
                .thenReturn(new BigDecimal(added));

        when(txRepo.sumByCustomerAndTypes(1L, BalanceService.REDUCES))
                .thenReturn(new BigDecimal(reduced));
    }

    @Test
    void pendingIsCreditPlusFineMinusPaymentMinusWaiver() {
        stubTotals("7450", "1800");

        assertEquals(0, new BigDecimal("5650")
                .compareTo(balanceService.pendingBalance(1L)));
    }

    @Test
    void emptyLedgerGivesZeroInsteadOfCrashing() {
        assertEquals(0, BigDecimal.ZERO
                .compareTo(balanceService.pendingBalance(1L)));
    }

    @Test
    void statusIsClearedWhenNothingIsPending() {
        stubTotals("1000", "1000");

        assertEquals(CustomerStatus.CLEARED, balanceService.status(1L));
    }

    @Test
    void statusIsOverdueWhenCustomerOwesAndACreditIsPastDue() {
        stubTotals("1000", "0");

        when(txRepo.existsByCustomerIdAndTypeAndDueDateBefore(
                eq(1L), eq(TransactionType.CREDIT), any(LocalDate.class)))
                .thenReturn(true);

        assertEquals(CustomerStatus.OVERDUE, balanceService.status(1L));
    }

    @Test
    void statusIsPendingWhenCustomerOwesButNothingIsLate() {
        stubTotals("1000", "0");

        when(txRepo.existsByCustomerIdAndTypeAndDueDateBefore(
                eq(1L), eq(TransactionType.CREDIT), any(LocalDate.class)))
                .thenReturn(false);

        assertEquals(CustomerStatus.PENDING, balanceService.status(1L));
    }
}
