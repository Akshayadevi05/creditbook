
package com.creditbook.service;

import com.creditbook.dto.MonthlyReport;
import com.creditbook.dto.ReportRow;
import com.creditbook.entity.Customer;
import com.creditbook.entity.Transaction;
import com.creditbook.exception.BadRequestException;
import com.creditbook.exception.ResourceNotFoundException;
import com.creditbook.repository.BranchRepository;
import com.creditbook.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository txRepo;
    private final BranchRepository branchRepo;

    private static class Totals {
        Customer customer;
        BigDecimal credit = BigDecimal.ZERO;
        BigDecimal fine = BigDecimal.ZERO;
        BigDecimal paid = BigDecimal.ZERO;
        BigDecimal waived = BigDecimal.ZERO;
    }

    public MonthlyReport monthly(int year, int month, Long branchId) {
        if (month < 1 || month > 12 || year < 2000 || year > 2100) {
            throw new BadRequestException("Choose a valid month and year");
        }

        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        String branchName = "All branches";
        List<Transaction> entries;

        if (branchId == null) {
            entries = txRepo.findForReport(from, to);
        } else {
            branchName = branchRepo.findById(branchId)
                    .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId))
                    .getName();
            entries = txRepo.findForReportByBranch(from, to, branchId);
        }

        Map<Long, Totals> byCustomer = new LinkedHashMap<>();

        for (Transaction t : entries) {
            Totals totals = byCustomer.computeIfAbsent(t.getCustomer().getId(), id -> {
                Totals created = new Totals();
                created.customer = t.getCustomer();
                return created;
            });

            switch (t.getType()) {
                case CREDIT -> totals.credit = totals.credit.add(t.getAmount());
                case FINE -> totals.fine = totals.fine.add(t.getAmount());
                case PAYMENT -> totals.paid = totals.paid.add(t.getAmount());
                case WAIVER -> totals.waived = totals.waived.add(t.getAmount());
            }
        }

        List<ReportRow> rows = byCustomer.values().stream()
                .map(x -> new ReportRow(
                        x.customer.getId(), x.customer.getName(),
                        x.credit, x.fine, x.paid, x.waived,
                        x.credit.add(x.fine).subtract(x.paid).subtract(x.waived)))
                .sorted(Comparator.comparing(ReportRow::balance).reversed())
                .toList();

        BigDecimal credit = sum(rows.stream().map(ReportRow::credit).toList());
        BigDecimal fine = sum(rows.stream().map(ReportRow::fine).toList());
        BigDecimal paid = sum(rows.stream().map(ReportRow::paid).toList());
        BigDecimal waived = sum(rows.stream().map(ReportRow::waived).toList());
        BigDecimal net = credit.add(fine).subtract(paid).subtract(waived);

        return new MonthlyReport(year, month, branchId, branchName,
                credit, paid, fine, waived, net, rows);
    }

    private BigDecimal sum(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
