
package com.creditbook.service;

import com.creditbook.entity.ShopSettings;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import com.creditbook.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FineService {

    private final TransactionRepository txRepo;
    private final BalanceService balanceService;
    private final SettingsService settingsService;

    // every day at 12:05 AM India time
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Kolkata")
    public void runDaily() {
        int count = applyFines();
        log.info("Daily fine job finished. Fines added: {}", count);
    }

    public int applyFines() {
        ShopSettings settings = settingsService.get();
        LocalDate limit = LocalDate.now().minusDays(settings.getGraceDays());
        List<Transaction> overdue = txRepo.findByTypeAndFineAppliedFalseAndDueDateBefore(
                TransactionType.CREDIT, limit);

        int added = 0;
        for (Transaction credit : overdue) {
            Long customerId = credit.getCustomer().getId();

            // fine only if the customer still owes money
            if (balanceService.pendingBalance(customerId).compareTo(BigDecimal.ZERO) > 0) {
                Transaction fine = new Transaction();
                fine.setCustomer(credit.getCustomer());
                fine.setBranch(credit.getBranch());
                fine.setType(TransactionType.FINE);
                fine.setAmount(settings.getFineAmount());
                fine.setTxnDate(LocalDate.now());
                fine.setNote("Late fine for credit #" + credit.getId());
                txRepo.save(fine);
                added++;
            }

            // mark as handled so the same credit is never fined twice
            credit.setFineApplied(true);
            txRepo.save(credit);
        }
        return added;
    }
}
