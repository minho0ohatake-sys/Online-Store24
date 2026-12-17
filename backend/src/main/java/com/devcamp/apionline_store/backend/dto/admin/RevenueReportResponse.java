package com.devcamp.apionline_store.backend.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueReportResponse(
        LocalDate from,
        LocalDate to,
        String groupBy,
        BigDecimal totalRevenue,
        long totalOrders,
        List<RevenuePoint> points
) {
}
