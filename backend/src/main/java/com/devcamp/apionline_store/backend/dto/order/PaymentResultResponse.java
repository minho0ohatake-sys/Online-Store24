package com.devcamp.apionline_store.backend.dto.order;

import java.math.BigDecimal;

public record PaymentResultResponse(
        boolean success,
        String rspCode,
        String orderCode,
        String responseCode,
        String transactionStatus,
        String message,
        BigDecimal amount
) {
}
