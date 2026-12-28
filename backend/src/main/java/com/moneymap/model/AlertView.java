package com.moneymap.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlertView(
        long alertId,
        long transactionId,
        LocalDate date,
        String description,
        BigDecimal amount,
        String category,
        BigDecimal score,
        String method) {
}