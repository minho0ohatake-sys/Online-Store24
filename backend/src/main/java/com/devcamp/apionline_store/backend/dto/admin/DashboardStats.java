package com.devcamp.apionline_store.backend.dto.admin;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStats(
        BigDecimal totalRevenue,
        long totalOrders,
        long totalCustomers,
        long totalProducts,
        BigDecimal revenueLast7Days,
        List<RevenuePoint> revenueTrend
) {
}
