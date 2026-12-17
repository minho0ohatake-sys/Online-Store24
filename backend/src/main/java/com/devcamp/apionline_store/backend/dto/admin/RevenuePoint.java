package com.devcamp.apionline_store.backend.dto.admin;

import java.math.BigDecimal;

public record RevenuePoint(String label, BigDecimal revenue, long orderCount) {
}
