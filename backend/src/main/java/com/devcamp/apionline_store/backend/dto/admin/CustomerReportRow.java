package com.devcamp.apionline_store.backend.dto.admin;

import java.math.BigDecimal;

public record CustomerReportRow(
        Long customerId,
        String fullName,
        String phoneNumber,
        long orderCount,
        BigDecimal totalSpent,
        String tier
) {
}
