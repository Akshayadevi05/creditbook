package com.creditbook.entity;
public enum TransactionType {
    CREDIT, // groceries taken on credit
    PAYMENT, // money received from customer
    FINE, // late fine added by the system
    WAIVER // owner removes a fine or a small balance
}