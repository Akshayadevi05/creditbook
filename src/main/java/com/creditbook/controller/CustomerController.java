package com.creditbook.controller;
import com.creditbook.dto.CustomerRequest;
import com.creditbook.dto.CustomerResponse;
import com.creditbook.dto.TransactionResponse;
import com.creditbook.service.CustomerService;
import com.creditbook.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        return customerService.create(request);
    }

    @GetMapping
    public List<CustomerResponse> list(@RequestParam(required = false) String search) {
        return customerService.list(search);
    }
    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id) {
        return customerService.get(id);
    }
    @PutMapping("/{id}")
    public CustomerResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        return customerService.update(id, request);
    }
    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> ledger(@PathVariable Long id) {
        return transactionService.ledger(id);
    }
}