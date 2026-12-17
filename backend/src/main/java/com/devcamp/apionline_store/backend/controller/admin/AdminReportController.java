package com.devcamp.apionline_store.backend.controller.admin;

import com.devcamp.apionline_store.backend.dto.admin.CustomerReportResponse;
import com.devcamp.apionline_store.backend.dto.admin.DashboardStats;
import com.devcamp.apionline_store.backend.dto.admin.RevenueReportResponse;
import com.devcamp.apionline_store.backend.service.ExcelExportService;
import com.devcamp.apionline_store.backend.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
public class AdminReportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportService reportService;
    private final ExcelExportService excelExportService;

    public AdminReportController(ReportService reportService, ExcelExportService excelExportService) {
        this.reportService = reportService;
        this.excelExportService = excelExportService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> dashboard() {
        return ResponseEntity.ok(reportService.dashboard());
    }

    @GetMapping("/reports/revenue")
    public ResponseEntity<RevenueReportResponse> revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "day") String groupBy) {
        return ResponseEntity.ok(reportService.revenue(from, to, groupBy));
    }

    @GetMapping("/reports/revenue/export")
    public ResponseEntity<byte[]> exportRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "day") String groupBy) {
        RevenueReportResponse report = reportService.revenue(from, to, groupBy);
        return download(excelExportService.revenueExcel(report), "doanh-thu-" + report.from() + ".xlsx");
    }

    @GetMapping("/reports/customers")
    public ResponseEntity<CustomerReportResponse> customers(
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String tier) {
        return ResponseEntity.ok(reportService.customers(sortBy, tier));
    }

    @GetMapping("/reports/customers/export")
    public ResponseEntity<byte[]> exportCustomers(
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String tier) {
        CustomerReportResponse report = reportService.customers(sortBy, tier);
        return download(excelExportService.customerExcel(report), "khach-hang.xlsx");
    }

    private ResponseEntity<byte[]> download(byte[] data, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(XLSX);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(data);
    }
}
