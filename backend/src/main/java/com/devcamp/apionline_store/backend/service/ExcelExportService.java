package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.admin.CustomerReportResponse;
import com.devcamp.apionline_store.backend.dto.admin.CustomerReportRow;
import com.devcamp.apionline_store.backend.dto.admin.RevenueReportResponse;
import com.devcamp.apionline_store.backend.dto.admin.RevenuePoint;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;

@Service
public class ExcelExportService {

    public byte[] revenueExcel(RevenueReportResponse report) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Doanh thu");
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle moneyStyle = moneyStyle(workbook);

            Row header = sheet.createRow(0);
            String[] columns = {"Kỳ", "Doanh thu (VND)", "Số đơn"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (RevenuePoint point : report.points()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(point.label());
                Cell revenue = row.createCell(1);
                revenue.setCellValue(point.revenue() == null ? 0 : point.revenue().doubleValue());
                revenue.setCellStyle(moneyStyle);
                row.createCell(2).setCellValue(point.orderCount());
            }

            Row total = sheet.createRow(rowIndex + 1);
            total.createCell(0).setCellValue("Tổng cộng");
            Cell totalRevenue = total.createCell(1);
            totalRevenue.setCellValue(report.totalRevenue() == null ? 0 : report.totalRevenue().doubleValue());
            totalRevenue.setCellStyle(moneyStyle);
            total.createCell(2).setCellValue(report.totalOrders());

            sheet.setColumnWidth(0, 22 * 256);
            sheet.setColumnWidth(1, 20 * 256);
            sheet.setColumnWidth(2, 12 * 256);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Không xuất được file Excel", e);
        }
    }

    public byte[] customerExcel(CustomerReportResponse report) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Khách hàng");
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle moneyStyle = moneyStyle(workbook);

            Row header = sheet.createRow(0);
            String[] columns = {"Mã KH", "Họ tên", "Số điện thoại", "Số đơn", "Tổng chi tiêu (VND)", "Hạng"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (CustomerReportRow rowData : report.rows()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(rowData.customerId());
                row.createCell(1).setCellValue(rowData.fullName());
                row.createCell(2).setCellValue(rowData.phoneNumber());
                row.createCell(3).setCellValue(rowData.orderCount());
                Cell spent = row.createCell(4);
                BigDecimal total = rowData.totalSpent();
                spent.setCellValue(total == null ? 0 : total.doubleValue());
                spent.setCellStyle(moneyStyle);
                row.createCell(5).setCellValue(rowData.tier());
            }

            sheet.setColumnWidth(0, 10 * 256);
            sheet.setColumnWidth(1, 28 * 256);
            sheet.setColumnWidth(2, 16 * 256);
            sheet.setColumnWidth(3, 10 * 256);
            sheet.setColumnWidth(4, 22 * 256);
            sheet.setColumnWidth(5, 14 * 256);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Không xuất được file Excel", e);
        }
    }

    private CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle moneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        return style;
    }
}
