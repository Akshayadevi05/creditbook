
package com.creditbook.service;

import com.creditbook.dto.TransactionRequest;
import com.creditbook.dto.TransactionResponse;
import com.creditbook.entity.Branch;
import com.creditbook.entity.Customer;
import com.creditbook.entity.Role;
import com.creditbook.entity.ShopSettings;
import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import com.creditbook.entity.User;
import com.creditbook.exception.BadRequestException;
import com.creditbook.exception.ForbiddenException;
import com.creditbook.repository.BranchRepository;
import com.creditbook.repository.CustomerRepository;
import com.creditbook.repository.TransactionRepository;
import com.creditbook.security.AuthUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository txRepo;
    @Mock
    private CustomerRepository customerRepo;
    @Mock
    private BranchRepository branchRepo;
    @Mock
    private BalanceService balanceService;
    @Mock
    private SettingsService settingsService;

    @InjectMocks
    private TransactionService transactionService;

    @AfterEach
    void clearLogin() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Role role, Long branchId) {
        User user = new User();
        user.setId(10L);
        user.setName("Test person");
        user.setEmail("test@murugan.in");
        user.setPasswordHash("x");
        user.setRole(role);

        if (branchId != null) {
            Branch branch = new Branch();
            branch.setId(branchId);
            branch.setName("Branch " + branchId);
            user.setBranch(branch);
        }

        AuthUser auth = new AuthUser(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        auth, null, auth.getAuthorities()));
    }

    private TransactionRequest request(
            Long branchId, TransactionType type, String amount) {
        return new TransactionRequest(
                1L, branchId, type, new BigDecimal(amount),
                null, null, "test");
    }

    private void stubCustomerAndBranch() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Ravi");

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Main Branch");

        when(customerRepo.findById(1L))
                .thenReturn(Optional.of(customer));
        when(branchRepo.findById(1L))
                .thenReturn(Optional.of(branch));
    }

    @Test
    void staffCannotAddAnEntryForAnotherBranch() {
        loginAs(Role.STAFF, 1L);

        assertThrows(ForbiddenException.class,
                () -> transactionService.add(
                        request(2L, TransactionType.CREDIT, "100")));
    }

    @Test
    void staffCannotWaive() {
        loginAs(Role.STAFF, 1L);

        assertThrows(ForbiddenException.class,
                () -> transactionService.add(
                        request(1L, TransactionType.WAIVER, "10")));
    }

    @Test
    void paymentMoreThanPendingIsRejected() {
        loginAs(Role.OWNER, null);
        stubCustomerAndBranch();

        when(balanceService.pendingBalance(1L))
                .thenReturn(new BigDecimal("1000"));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> transactionService.add(
                        request(1L, TransactionType.PAYMENT, "5000")));

        assertTrue(ex.getMessage()
                .contains("more than the pending balance"));
    }

    @Test
    void creditWithoutDueDateUsesTheShopDefaultDays() {
        loginAs(Role.OWNER, null);
        stubCustomerAndBranch();

        ShopSettings settings = new ShopSettings();
        settings.setDefaultCreditDays(15);

        when(settingsService.get()).thenReturn(settings);

        when(txRepo.save(any(Transaction.class)))
                .thenAnswer(call -> call.getArgument(0));

        TransactionResponse response = transactionService.add(
                request(1L, TransactionType.CREDIT, "300"));

        assertEquals(
                response.txnDate().plusDays(15),
                response.dueDate());
    }
}
