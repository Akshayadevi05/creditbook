
package com.creditbook.service;

import com.creditbook.dto.MonthlyReport;
import com.creditbook.dto.ReportRow;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Component
public class PdfExporter {

    private static final String[] HEADERS = {
            "Customer", "Credit", "Fine", "Paid", "Waived", "Balance"
    };

    public byte[] export(MonthlyReport r, String shopName) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

            String monthName = Month.of(r.month())
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            doc.add(new Paragraph(shopName + " - Monthly report", titleFont));
            doc.add(new Paragraph(monthName + " " + r.year() + " | " + r.branchName(), normal));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Credit given: Rs. " + amt(r.creditGiven()), normal));
            doc.add(new Paragraph("Received: Rs. " + amt(r.received()), normal));
            doc.add(new Paragraph("Fines added: Rs. " + amt(r.finesAdded()), normal));
            doc.add(new Paragraph("Waived: Rs. " + amt(r.waived()), normal));
            doc.add(new Paragraph("Net pending (this month): Rs. " + amt(r.netPending()), bold));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(HEADERS.length);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.2f, 1.6f, 1.2f, 1.6f, 1.4f, 1.8f});

            for (int i = 0; i < HEADERS.length; i++) {
                table.addCell(cell(
                        HEADERS[i], bold,
                        i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT
                ));
            }

            for (ReportRow row : r.rows()) {
                table.addCell(cell(row.customerName(), normal, Element.ALIGN_LEFT));
                table.addCell(cell(amt(row.credit()), normal, Element.ALIGN_RIGHT));
                table.addCell(cell(amt(row.fine()), normal, Element.ALIGN_RIGHT));
                table.addCell(cell(amt(row.paid()), normal, Element.ALIGN_RIGHT));
                table.addCell(cell(amt(row.waived()), normal, Element.ALIGN_RIGHT));
                table.addCell(cell(amt(row.balance()), normal, Element.ALIGN_RIGHT));
            }

            doc.add(table);

        } catch (DocumentException e) {
            throw new IllegalStateException("Could not create the PDF", e);
        } finally {
            doc.close();
        }

        return out.toByteArray();
    }

    private PdfPCell cell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(4);
        return cell;
    }

    private String amt(BigDecimal value) {
        return String.format(Locale.ENGLISH, "%,.2f", value);
    }
}
