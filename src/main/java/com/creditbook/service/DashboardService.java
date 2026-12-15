
package com.creditbook.service;

import com.creditbook.dto.ChartPoint;
import com.creditbook.dto.DashboardOverview;
import com.creditbook.dto.DashboardSummary;
import com.creditbook.dto.TransactionResponse;
import com.creditbook.entity.CustomerStatus;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import com.creditbook.repository.CustomerRepository;
import com.creditbook.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.creditbook.service.MoneyUtil.nz;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository txRepo;
    private final CustomerRepository customerRepo;
    private final BalanceService balanceService;

    public DashboardSummary summary() {
        BigDecimal added = nz(txRepo.sumByTypes(BalanceService.ADDS));
        BigDecimal reduced = nz(txRepo.sumByTypes(BalanceService.REDUCES));

        LocalDate today = LocalDate.now();
        LocalDate first = today.withDayOfMonth(1);
        LocalDate last = today.withDayOfMonth(today.lengthOfMonth());
        BigDecimal received = nz(txRepo.sumByTypeBetween(TransactionType.PAYMENT, first, last));

        long overdue = customerRepo.findAll().stream()
                .filter(c -> balanceService.status(c.getId()) == CustomerStatus.OVERDUE)
                .count();

        return new DashboardSummary(added.subtract(reduced), received, customerRepo.count(), overdue);
    }

    // NEW in Week 4
    public DashboardOverview overview() {
        LocalDate today = LocalDate.now();
        YearMonth thisMonth = YearMonth.from(today);

        // one slot per month: [0] = credit total, [1] = payment total
        Map<YearMonth, BigDecimal[]> months = new LinkedHashMap<>();

        for (int i = 5; i >= 0; i--) {
            months.put(
                    thisMonth.minusMonths(i),
                    new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO}
            );
        }

        LocalDate from = thisMonth.minusMonths(5).atDay(1);

        for (Transaction t : txRepo.findByTxnDateBetween(from, today)) {
            BigDecimal[] sums = months.get(YearMonth.from(t.getTxnDate()));

            if (sums == null) {
                continue;
            }

            if (t.getType() == TransactionType.CREDIT) {
                sums[0] = sums[0].add(t.getAmount());
            } else if (t.getType() == TransactionType.PAYMENT) {
                sums[1] = sums[1].add(t.getAmount());
            }
        }

        List<ChartPoint> chart = months.entrySet().stream()
                .map(e -> new ChartPoint(
                        e.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        e.getValue()[0],
                        e.getValue()[1]
                ))
                .toList();

        long finesToday = txRepo.countByTypeAndTxnDate(TransactionType.FINE, today);

        List<TransactionResponse> recent = txRepo.findTop10ByOrderByIdDesc()
                .stream()
                .map(TransactionResponse::from)
                .toList();

        return new DashboardOverview(finesToday, chart, recent);
    }
}
