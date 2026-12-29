package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ttknp.maintenancesystembackendmodify.entities.IncomeReport;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Draws the income of a period on A4: the totals first, then every invoice */
@Service
public class IncomeReportPdfService extends ThaiPdf {

    public IncomeReportPdfService() throws IOException {
    }

    public byte[] create(IncomeReport report) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, MARGIN, MARGIN, MARGIN, 64);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        writer.setPageEvent(new Footer("รายงานสรุปรายได้ พิมพ์เมื่อ " + date(LocalDate.now())));
        document.addTitle("Income report");
        document.open();
        document.add(header("รายงานสรุปรายได้", "Income report", facts(report)));
        document.add(totals(report));
        if (report.invoices().isEmpty()) {
            Paragraph nothing = text("ไม่มีใบแจ้งค่าใช้จ่ายในช่วงเวลานี้", 12, MUTED);
            nothing.setAlignment(Element.ALIGN_CENTER);
            nothing.setSpacingBefore(48);
            document.add(nothing);
        } else {
            // may be long, and comes first, so it is the only one that may run over to the next page
            document.add(summary("รายได้ตามเดือน", "By month", report.byMonth(), ThaiText::month, report.total()));
            if (report.type() == null) {
                document.add(together(summary("รายได้ตามประเภทงาน", "By type of work", report.byType(), name -> name, report.total())));
            }
            document.add(together(summary("รายได้ตามบริษัท", "By company", report.byCompany(), name -> name, report.total())));
            document.add(invoices(report));
        }
        Paragraph note = text("รายได้คิดจากยอดในใบแจ้งค่าใช้จ่าย ตามวันที่ออกใบแจ้ง ไม่ได้แสดงว่าชำระเงินแล้วหรือไม่", 9, MUTED);
        note.setSpacingBefore(12);
        document.add(note);
        document.close();
        return out.toByteArray();
    }

    private static String[] facts(IncomeReport report) {
        List<String> facts = new ArrayList<>();
        if (report.from() == null && report.to() == null) {
            facts.add("ทุกช่วงเวลา");
        }
        if (report.from() != null) {
            facts.add("ตั้งแต่ " + date(report.from()));
        }
        if (report.to() != null) {
            facts.add("ถึง " + date(report.to()));
        }
        if (report.type() != null) {
            facts.add("เฉพาะงาน " + report.type());
        }
        return facts.toArray(String[]::new);
    }

    private PdfPTable totals(IncomeReport report) {
        PdfPTable table = table(22, 2.4f, 1, 1.3f);
        PdfPCell total = cell();
        total.setBackgroundColor(INK);
        total.setPadding(14);
        total.setPaddingTop(8);
        total.addElement(text("รายได้รวม  Total income", 10, LINE));
        total.addElement(text(baht(report.total()), 24, Color.WHITE));
        total.addElement(text(ThaiText.baht(report.total()), 10, LINE));
        table.addCell(total);
        String[][] facts = {
                {"จำนวนใบแจ้ง", "Invoices", String.format("%,d ใบ", report.invoices().size())},
                {"เฉลี่ยต่อใบ", "Average", baht(report.average())}
        };
        for (String[] fact : facts) {
            PdfPCell cell = cell();
            cell.setBackgroundColor(TINT);
            cell.setPadding(14);
            cell.setPaddingTop(8);
            cell.addElement(text(fact[0], 10, INK));
            cell.addElement(text(fact[1], 9, MUTED));
            cell.addElement(text(fact[2], 15, INK));
            table.addCell(cell);
        }
        return table;
    }

    private <K> PdfPTable summary(String thai, String english, List<IncomeReport.Line<K>> lines, Function<K, String> name, long total) {
        PdfPTable table = table(22, 6, 2, 2, 3);
        heading(table, thai, english);
        columns(table, 1, "", "จำนวนใบ", "สัดส่วน", "จำนวนเงิน");
        for (IncomeReport.Line<K> line : lines) {
            table.addCell(row(text(name.apply(line.name()), 11, INK)));
            table.addCell(row(right(text(String.format("%,d", line.count()), 11, INK))));
            table.addCell(row(right(text(total == 0 ? "-" : String.format("%.1f%%", 100.0 * line.amount() / total), 11, MUTED))));
            table.addCell(row(right(text(baht(line.amount()), 11, INK))));
        }
        return table;
    }

    private static PdfPTable together(PdfPTable table) {
        table.setKeepTogether(true);
        return table;
    }

    private PdfPTable invoices(IncomeReport report) {
        PdfPTable table = table(22, 1.1f, 2.6f, 4, 2.9f, 4, 2.2f);
        heading(table, "ใบแจ้งค่าใช้จ่ายทั้งหมด", "Invoices");
        columns(table, 5, "เลขที่", "วันที่", "ผู้พักอาศัย", "ประเภทงาน", "บริษัท", "จำนวนเงิน");
        for (Invoice invoice : report.invoices()) {
            InvoiceDetail detail = invoice.getInvoiceDetail();
            table.addCell(row(text(String.valueOf(invoice.getiId()), 9.5f, MUTED)));
            table.addCell(row(text(ThaiText.shortDate(invoice.getDateCreate()), 9.5f, INK)));
            PdfPCell resident = row(text(orDash(detail.getUser().getFullname()), 9.5f, INK));
            resident.addElement(text("ห้อง " + orDash(detail.getUser().getRoomNumber()), 8.5f, MUTED));
            table.addCell(resident);
            table.addCell(row(text(orDash(detail.getProblem().getType()), 9.5f, INK)));
            table.addCell(row(text(orDash(detail.getCompany().getName()), 9.5f, INK)));
            table.addCell(row(right(text(baht(IncomeReport.amountOf(invoice)), 9.5f, INK))));
        }
        PdfPCell label = row(text("รวม " + String.format("%,d ใบ", report.invoices().size()), 11, INK));
        label.setColspan(4);
        PdfPCell total = row(right(text(baht(report.total()), 11, INK)));
        total.setColspan(2);
        for (PdfPCell cell : List.of(label, total)) {
            cell.setBackgroundColor(TINT);
            cell.setPadding(8);
            cell.setPaddingTop(4);
            table.addCell(cell);
        }
        return table;
    }

    /** The heading and the names of the columns come back on every page the table runs over to */
    private void heading(PdfPTable table, String thai, String english) {
        PdfPCell heading = cell();
        heading.setColspan(table.getNumberOfColumns());
        heading.setPaddingBottom(4);
        Paragraph title = text(thai, 13, INK);
        title.add(text("  " + english, 9, MUTED));
        heading.addElement(title);
        table.addCell(heading);
        table.setHeaderRows(2);
    }

    /** The columns from firstNumber on hold numbers, which are on the right */
    private void columns(PdfPTable table, int firstNumber, String... names) {
        for (int i = 0; i < names.length; i++) {
            Paragraph name = text(names[i], 9, MUTED);
            PdfPCell cell = cell();
            cell.setPaddingBottom(5);
            cell.setPaddingRight(i < names.length - 1 && i < firstNumber ? 8 : 0);
            cell.addElement(i >= firstNumber ? right(name) : name);
            table.addCell(cell);
        }
    }

    private static PdfPCell row(Paragraph content) {
        PdfPCell cell = cell();
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColor(LINE);
        cell.setPaddingTop(2);
        cell.setPaddingBottom(6);
        cell.setPaddingRight(content.getAlignment() == Element.ALIGN_RIGHT ? 0 : 8);
        cell.addElement(content);
        return cell;
    }

    private static String baht(long amount) {
        return String.format("฿%,d", amount);
    }

    private static String date(LocalDate date) {
        return ThaiText.date(java.sql.Date.valueOf(date));
    }

}
