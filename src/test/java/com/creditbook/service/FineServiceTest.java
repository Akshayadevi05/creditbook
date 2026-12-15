package com.creditbook.service;

import com.creditbook.entity.Branch;
import com.creditbook.entity.Customer;
import com.creditbook.entity.ShopSettings;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import com.creditbook.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FineServiceTest {

    @Mock
    private TransactionRepository txRepo;
    @Mock
    private BalanceService balanceService;
    @Mock
    private SettingsService settingsService;

    @InjectMocks
    private FineService fineService;

    private ShopSettings settings() {
        ShopSettings s = new ShopSettings();
        s.setShopName("Test Shop");
        s.setFineAmount(new BigDecimal("50"));
        s.setGraceDays(3);
        s.setDefaultCreditDays(30);
        return s;
    }

    private Transaction overdueCredit() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Ravi");
        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Main Branch");

        Transaction credit = new Transaction();
        credit.setId(7L);
        credit.setCustomer(customer);
        credit.setBranch(branch);
        credit.setType(TransactionType.CREDIT);
        credit.setAmount(new BigDecimal("500"));
        credit.setTxnDate(LocalDate.now().minusDays(40));
        credit.setDueDate(LocalDate.now().minusDays(10));
        return credit;
    }

    private void stubOverdueList(Transaction credit) {
        when(settingsService.get()).thenReturn(settings());
        when(txRepo.findByTypeAndFineAppliedFalseAndDueDateBefore(
                eq(TransactionType.CREDIT), any(LocalDate.class))).thenReturn(List.of(credit));
    }

    @Test
    void addsOneFineWhenCustomerStillOwesMoney() {
        Transaction credit = overdueCredit();
        stubOverdueList(credit);
        when(balanceService.pendingBalance(1L)).thenReturn(new BigDecimal("500"));
        int added = fineService.applyFines();

        assertEquals(1, added);
        assertTrue(credit.isFineApplied());

        ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
        verify(txRepo, times(2)).save(saved.capture());
        Transaction fine = saved.getAllValues().get(0);
        assertEquals(TransactionType.FINE, fine.getType());
        assertEquals(0, new BigDecimal("50").compareTo(fine.getAmount()));
    }

    @Test
    void addsNoFineWhenCustomerAlreadyPaidButStillMarksCreditAsHandled() {
        Transaction credit = overdueCredit();
        stubOverdueList(credit);
        when(balanceService.pendingBalance(1L)).thenReturn(BigDecimal.ZERO);

        int added = fineService.applyFines();

        assertEquals(0, added);
        assertTrue(credit.isFineApplied());
        verify(txRepo, times(1)).save(credit);
    }
}