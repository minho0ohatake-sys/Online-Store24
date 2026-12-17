package com.devcamp.apionline_store.backend.dto.admin;

import java.util.List;

public record CustomerReportResponse(long totalCustomers, List<CustomerReportRow> rows) {
}
