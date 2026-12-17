package com.devcamp.apionline_store.backend.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportServiceTierTest {

    private final ReportService reportService = new ReportService(null);

    @Test
    void classifiesCustomerTiers() {
        assertEquals("Bạch kim", reportService.tierOf(new BigDecimal("50000001")));
        assertEquals("Vàng", reportService.tierOf(new BigDecimal("50000000")));
        assertEquals("Vàng", reportService.tierOf(new BigDecimal("20000001")));
        assertEquals("Bạc", reportService.tierOf(new BigDecimal("20000000")));
        assertEquals("Bạc", reportService.tierOf(new BigDecimal("10000001")));
        assertEquals("Vip", reportService.tierOf(new BigDecimal("10000000")));
        assertEquals("Vip", reportService.tierOf(new BigDecimal("5000001")));
        assertEquals("Thường", reportService.tierOf(new BigDecimal("5000000")));
        assertEquals("Thường", reportService.tierOf(null));
    }
}
