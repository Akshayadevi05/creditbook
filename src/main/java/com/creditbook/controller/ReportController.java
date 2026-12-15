
package com.creditbook.controller;

import com.creditbook.dto.MonthlyReport;
import com.creditbook.service.ExcelExporter;
import com.creditbook.service.PdfExporter;
import com.creditbook.service.ReportService;
import com.creditbook.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final SettingsService settingsService;
    private final ExcelExporter excelExporter;
    private final PdfExporter pdfExporter;

    @GetMapping("/monthly")
    public MonthlyReport monthly(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Long branchId) {
        return reportService.monthly(year, month, branchId);
    }

    @GetMapping("/monthly/excel")
    public ResponseEntity<byte[]> excel(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Long branchId) throws IOException {

        MonthlyReport report = reportService.monthly(year, month, branchId);
        byte[] data = excelExporter.export(report, settingsService.get().getShopName());

        return file(data, name(year, month, "xlsx"),
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @GetMapping("/monthly/pdf")
    public ResponseEntity<byte[]> pdf(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) Long branchId) {

        MonthlyReport report = reportService.monthly(year, month, branchId);
        byte[] data = pdfExporter.export(report, settingsService.get().getShopName());

        return file(data, name(year, month, "pdf"), MediaType.APPLICATION_PDF);
    }

    private String name(int year, int month, String extension) {
        return "CreditBook_Report_" + year + "-"
                + String.format("%02d", month) + "." + extension;
    }

    private ResponseEntity<byte[]> file(
            byte[] data, String fileName, MediaType type) {

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(type)
                .body(data);
    }
}
