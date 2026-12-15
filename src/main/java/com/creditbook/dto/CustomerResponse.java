package com.creditbook.dto;
import com.creditbook.entity.CustomerStatus;
import java.math.BigDecimal;
public record CustomerResponse(
        Long id,
        String name,
        String phone,
        String address,
        BigDecimal pendingBalance,
        CustomerStatus status) {

        }