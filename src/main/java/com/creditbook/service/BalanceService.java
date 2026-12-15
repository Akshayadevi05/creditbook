package com.creditbook.service;
import com.creditbook.entity.CustomerStatus;
import com.creditbook.entity.TransactionType;
import com.creditbook.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static com.creditbook.service.MoneyUtil.nz;
@Service
@RequiredArgsConstructor
public class BalanceService {
    public static final List<TransactionType> ADDS = List.of(TransactionType.CREDIT, TransactionType.FINE);
    public static final List<TransactionType> REDUCES = List.of(TransactionType.PAYMENT, TransactionType.WAIVER);
    private final TransactionRepository txRepo;

    // pending = CREDIT + FINE - PAYMENT - WAIVER
    public BigDecimal pendingBalance(Long customerId) {
        BigDecimal added = nz(txRepo.sumByCustomerAndTypes(customerId, ADDS));
        BigDecimal reduced = nz(txRepo.sumByCustomerAndTypes(customerId, REDUCES));
        return added.subtract(reduced);
    }

    public CustomerStatus status(Long customerId) {
        BigDecimal pending = pendingBalance(customerId);
        if (pending.compareTo(BigDecimal.ZERO) <= 0) {
            return CustomerStatus.CLEARED;
        }
        boolean hasPastDue = txRepo.existsByCustomerIdAndTypeAndDueDateBefore(
                customerId, TransactionType.CREDIT, LocalDate.now());
        return hasPastDue ? CustomerStatus.OVERDUE : CustomerStatus.PENDING;
    }
}