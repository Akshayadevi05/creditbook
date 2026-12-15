package com.creditbook.dto;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyReport(
        int year,
        int month,
        Long branchId,
        String branchName,
        BigDecimal creditGiven,
        BigDecimal received,
        BigDecimal finesAdded,
        BigDecimal waived,
        BigDecimal netPending,
        List<ReportRow> rows) {
}