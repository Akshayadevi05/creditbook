
package com.creditbook.service;

import com.creditbook.dto.TransactionRequest;
import com.creditbook.dto.TransactionResponse;
import com.creditbook.entity.Branch;
import com.creditbook.entity.Customer;
import com.creditbook.entity.Role;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import com.creditbook.exception.BadRequestException;
import com.creditbook.exception.ForbiddenException;
import com.creditbook.exception.ResourceNotFoundException;
import com.creditbook.repository.BranchRepository;
import com.creditbook.repository.CustomerRepository;
import com.creditbook.repository.TransactionRepository;
import com.creditbook.security.AuthUser;
import com.creditbook.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository txRepo;
    private final CustomerRepository customerRepo;
    private final BranchRepository branchRepo;
    private final BalanceService balanceService;
    private final SettingsService settingsService;

    @Transactional
    public TransactionResponse add(TransactionRequest r) {
        // staff rules (Week 2)
        AuthUser me = CurrentUser.get();
        if (me.getRole() == Role.STAFF) {

            if (r.type() != TransactionType.CREDIT && r.type() != TransactionType.PAYMENT) {
                throw new ForbiddenException("Staff can add only CREDIT and PAYMENT entries");
            }
            if (!r.branchId().equals(me.getBranchId())) {
                throw new ForbiddenException("Staff can add entries only for their own branch");
            }
        }

        Customer customer = customerRepo.findById(r.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + r.customerId()));
        Branch branch = branchRepo.findById(r.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + r.branchId()));

        LocalDate txnDate = r.txnDate() != null ? r.txnDate() : LocalDate.now();

        // payment or waiver can never be more than what the customer owes
        if (r.type() == TransactionType.PAYMENT || r.type() == TransactionType.WAIVER) {
            BigDecimal pending = balanceService.pendingBalance(customer.getId());
            if (r.amount().compareTo(pending) > 0) {
                throw new BadRequestException(
                        "Amount " + r.amount() + " is more than the pending balance " + pending);
            }
        }

        Transaction t = new Transaction();
        t.setCustomer(customer);
        t.setBranch(branch);
        t.setType(r.type());
        t.setAmount(r.amount());
        t.setTxnDate(txnDate);
        t.setNote(r.note());

        if (r.type() == TransactionType.CREDIT) {
            // NEW in Week 4: default credit days come from the Settings screen
            int days = settingsService.get().getDefaultCreditDays();
            LocalDate due = r.dueDate() != null ? r.dueDate() : txnDate.plusDays(days);
            if (due.isBefore(txnDate)) {
                throw new BadRequestException("Due date cannot be before the transaction date");
            }
            t.setDueDate(due);
        }
        return TransactionResponse.from(txRepo.save(t));
    }

    public List<TransactionResponse> ledger(Long customerId) {
        if (!customerRepo.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return txRepo.findByCustomerIdOrderByTxnDateDescIdDesc(customerId)
                .stream().map(TransactionResponse::from).toList();
    }
}
