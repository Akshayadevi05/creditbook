
package com.creditbook.service;

import com.creditbook.dto.MonthlyReport;
import com.creditbook.dto.ReportRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Component
public class ExcelExporter {

    private static final String[] HEADERS = {
            "Customer", "Credit", "Fine", "Paid", "Waived", "Balance"
    };

    public byte[] export(MonthlyReport r, String shopName) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Monthly report");

            Font boldFont = workbook.createFont();
            boldFont.setBold(true);

            CellStyle bold = workbook.createCellStyle();
            bold.setFont(boldFont);

            int rowNum = 0;

            Row title = sheet.createRow(rowNum++);
            title.createCell(0).setCellValue(shopName + " - Monthly report");
            title.getCell(0).setCellStyle(bold);

            String monthName = Month.of(r.month())
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            sheet.createRow(rowNum++).createCell(0)
                    .setCellValue(monthName + " " + r.year() + " | " + r.branchName());

            rowNum++;

            rowNum = line(sheet, rowNum, "Credit given", r.creditGiven());
            rowNum = line(sheet, rowNum, "Received", r.received());
            rowNum = line(sheet, rowNum, "Fines added", r.finesAdded());
            rowNum = line(sheet, rowNum, "Waived", r.waived());
            rowNum = line(sheet, rowNum, "Net pending (this month)", r.netPending());

            rowNum++;

            Row head = sheet.createRow(rowNum++);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = head.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(bold);
            }

            for (ReportRow row : r.rows()) {
                Row x = sheet.createRow(rowNum++);
                x.createCell(0).setCellValue(row.customerName());
                x.createCell(1).setCellValue(row.credit().doubleValue());
                x.createCell(2).setCellValue(row.fine().doubleValue());
                x.createCell(3).setCellValue(row.paid().doubleValue());
                x.createCell(4).setCellValue(row.waived().doubleValue());
                x.createCell(5).setCellValue(row.balance().doubleValue());
            }

            sheet.setColumnWidth(0, 9000);

            for (int i = 1; i < HEADERS.length; i++) {
                sheet.setColumnWidth(i, 3600);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private int line(Sheet sheet, int rowNum, String label, BigDecimal value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value.doubleValue());
        return rowNum + 1;
    }
}
