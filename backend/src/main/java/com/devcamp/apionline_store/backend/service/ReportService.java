package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.admin.*;
import com.devcamp.apionline_store.backend.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ReportService {

    private final JdbcTemplate jdbcTemplate;

    public ReportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public RevenueReportResponse revenue(LocalDate from, LocalDate to, String groupBy) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(29) : from;
        if (start.isAfter(end)) {
            throw ApiException.badRequest("Ngày bắt đầu phải trước ngày kết thúc");
        }
        String group = groupBy == null || groupBy.isBlank() ? "day" : groupBy.toLowerCase(Locale.ROOT);
        String expression = switch (group) {
            case "day" -> "DATE(order_date)";
            case "week" -> "DATE_FORMAT(order_date, '%x-W%v')";
            case "month" -> "DATE_FORMAT(order_date, '%Y-%m')";
            default -> throw ApiException.badRequest("groupBy chỉ nhận day, week hoặc month");
        };

        String sql = "SELECT " + expression + " AS label, "
                + "COALESCE(SUM(total_amount), 0) AS revenue, COUNT(*) AS order_count "
                + "FROM orders WHERE status <> 'CANCELLED' AND order_date >= ? AND order_date < ? "
                + "GROUP BY label ORDER BY label";
        LocalDateTime startTime = start.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();

        List<RevenuePoint> points = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Object label = rs.getObject("label");
            return new RevenuePoint(label == null ? "" : label.toString(),
                    rs.getBigDecimal("revenue"), rs.getLong("order_count"));
        }, startTime, endTime);

        BigDecimal totalRevenue = points.stream().map(RevenuePoint::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalOrders = points.stream().mapToLong(RevenuePoint::orderCount).sum();
        return new RevenueReportResponse(start, end, group, totalRevenue, totalOrders, points);
    }

    @Transactional(readOnly = true)
    public CustomerReportResponse customers(String sortBy, String tier) {
        String sql = """
                SELECT c.id AS customer_id,
                       CONCAT(c.last_name, ' ', c.first_name) AS full_name,
                       c.phone_number,
                       COUNT(o.id) AS order_count,
                       COALESCE(SUM(o.total_amount), 0) AS total_spent
                FROM customers c
                JOIN orders o ON o.customer_id = c.id AND o.status <> 'CANCELLED'
                WHERE c.deleted = 0
                GROUP BY c.id, c.last_name, c.first_name, c.phone_number
                """;
        List<CustomerReportRow> rows = new ArrayList<>(jdbcTemplate.query(sql, (rs, rowNum) -> {
            BigDecimal spent = rs.getBigDecimal("total_spent");
            return new CustomerReportRow(rs.getLong("customer_id"), rs.getString("full_name"),
                    rs.getString("phone_number"), rs.getLong("order_count"), spent, tierOf(spent));
        }));

        if (tier != null && !tier.isBlank()) {
            rows.removeIf(r -> !r.tier().equalsIgnoreCase(tier.trim()));
        }

        Comparator<CustomerReportRow> comparator = "orderCount".equalsIgnoreCase(sortBy)
                ? Comparator.comparingLong(CustomerReportRow::orderCount).reversed()
                : Comparator.comparing(CustomerReportRow::totalSpent).reversed();
        rows.sort(comparator);
        return new CustomerReportResponse(rows.size(), rows);
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        BigDecimal totalRevenue = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status <> 'CANCELLED'",
                BigDecimal.class);
        Long totalOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE status <> 'CANCELLED'", Long.class);
        Long totalCustomers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE deleted = 0", Long.class);
        Long totalProducts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM products WHERE deleted = 0", Long.class);

        LocalDate today = LocalDate.now();
        RevenueReportResponse trend = revenue(today.minusDays(6), today, "day");
        return new DashboardStats(totalRevenue == null ? BigDecimal.ZERO : totalRevenue,
                totalOrders == null ? 0 : totalOrders,
                totalCustomers == null ? 0 : totalCustomers,
                totalProducts == null ? 0 : totalProducts,
                trend.totalRevenue(), trend.points());
    }

    public String tierOf(BigDecimal totalSpent) {
        if (totalSpent == null) {
            return "Thường";
        }
        if (totalSpent.compareTo(new BigDecimal("50000000")) > 0) {
            return "Bạch kim";
        }
        if (totalSpent.compareTo(new BigDecimal("20000000")) > 0) {
            return "Vàng";
        }
        if (totalSpent.compareTo(new BigDecimal("10000000")) > 0) {
            return "Bạc";
        }
        if (totalSpent.compareTo(new BigDecimal("5000000")) > 0) {
            return "Vip";
        }
        return "Thường";
    }
}
