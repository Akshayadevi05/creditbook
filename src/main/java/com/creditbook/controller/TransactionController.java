package com.creditbook.controller;
import com.creditbook.dto.TransactionRequest;
import com.creditbook.dto.TransactionResponse;
import com.creditbook.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse add(@Valid @RequestBody TransactionRequest request) {
        return transactionService.add(request);
    }
}
