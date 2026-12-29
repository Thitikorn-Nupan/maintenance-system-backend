package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** Draws one invoice as an A4 PDF */
@Service
public class InvoicePdfService extends ThaiPdf {

    public InvoicePdfService() throws IOException {
    }

    public byte[] create(Invoice invoice) {
        InvoiceDetail detail = invoice.getInvoiceDetail();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, MARGIN, MARGIN, MARGIN, 64);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        writer.setPageEvent(new Footer("ใบแจ้งค่าใช้จ่ายเลขที่ " + invoice.getiId()));
        document.addTitle("Invoice " + invoice.getiId());
        document.open();
        document.add(header("ใบแจ้งค่าใช้จ่าย", "Invoice", "เลขที่ " + invoice.getiId(), "วันที่ " + ThaiText.date(invoice.getDateCreate())));
        document.add(people(detail));
        document.add(job(detail));
        document.add(items(detail.getDescription()));
        document.add(total(detail.getCost()));
        document.add(signatures());
        document.close();
        return out.toByteArray();
    }

    private PdfPTable people(InvoiceDetail detail) {
        User user = detail.getUser();
        Company company = detail.getCompany();
        PdfPTable table = table(22, 1, 1);

        PdfPCell resident = cell();
        resident.setPaddingRight(16);
        resident.addElement(label("ผู้พักอาศัย", "Resident"));
        resident.addElement(text(orDash(user.getFullname()), 13, INK));
        resident.addElement(text("ห้อง " + orDash(user.getRoomNumber()), 10.5f, INK));
        resident.addElement(text("โทร. " + orDash(user.getPhone()), 10.5f, INK));
        table.addCell(resident);

        PdfPCell contractor = cell();
        contractor.setPaddingLeft(16);
        contractor.addElement(label("บริษัทที่ดำเนินการ", "Company"));
        contractor.addElement(text(orDash(company.getName()), 13, INK));
        contractor.addElement(text(orDash(company.getAddress()), 10.5f, INK));
        contractor.addElement(text("โทร. " + orDash(company.getcPhone()), 10.5f, INK));
        table.addCell(contractor);
        return table;
    }

    private PdfPTable job(InvoiceDetail detail) {
        PdfPTable table = table(20, 1, 1, 1);
        String[][] facts = {
                {"ประเภทงาน", "Type of work", orDash(detail.getProblem().getType())},
                {"วันที่เริ่มงาน", "Start date", ThaiText.date(detail.getDateStart())},
                {"วันที่เสร็จงาน", "End date", ThaiText.date(detail.getDateEnd())}
        };
        for (String[] fact : facts) {
            PdfPCell cell = cell();
            cell.setBackgroundColor(TINT);
            cell.setPadding(12);
            cell.setPaddingTop(6);
            cell.addElement(label(fact[0], fact[1]));
            cell.addElement(text(fact[2], 11.5f, INK));
            table.addCell(cell);
        }
        return table;
    }

    private PdfPTable items(String description) {
        PdfPTable table = table(22, 1, 12);
        table.setHeaderRows(1); // repeated when the list runs over to another page
        PdfPCell heading = cell();
        heading.setColspan(2);
        heading.setPaddingBottom(8);
        heading.addElement(label("รายการงานและวัสดุ", "Work and materials"));
        table.addCell(heading);

        List<String> lines = description == null ? List.of() : description.lines().map(String::trim).filter(line -> !line.isEmpty()).toList();
        if (lines.isEmpty()) {
            lines = List.of("-");
        }
        for (int i = 0; i < lines.size(); i++) {
            for (Paragraph content : List.of(text(String.valueOf(i + 1), 11, MUTED), text(lines.get(i), 11, INK))) {
                PdfPCell cell = cell();
                cell.setBorder(Rectangle.TOP);
                cell.setBorderColor(LINE);
                cell.setPaddingTop(3);
                cell.setPaddingBottom(8);
                cell.addElement(content);
                table.addCell(cell);
            }
        }
        return table;
    }

    private PdfPTable total(Float cost) {
        long amount = cost == null ? 0 : cost.longValue(); // the column has no decimals
        PdfPTable table = table(14, 3, 2);
        table.setKeepTogether(true);

        PdfPCell words = cell();
        words.setBackgroundColor(INK);
        words.setBorder(Rectangle.RIGHT); // covers the hairline between the two dark cells
        words.setBorderColor(INK);
        words.setBorderWidthRight(1);
        words.setPadding(14);
        words.setPaddingTop(8);
        words.addElement(text("ยอดรวมทั้งสิ้น  Total", 10, LINE));
        words.addElement(text(cost == null ? "-" : ThaiText.baht(amount), 11.5f, Color.WHITE));
        table.addCell(words);

        PdfPCell figure = cell();
        figure.setBackgroundColor(INK);
        figure.setPadding(14);
        figure.setPaddingTop(4);
        figure.setVerticalAlignment(Element.ALIGN_MIDDLE);
        figure.addElement(right(text(cost == null ? "-" : String.format("฿%,d", amount), 22, Color.WHITE)));
        table.addCell(figure);
        return table;
    }

    private PdfPTable signatures() {
        PdfPTable table = table(64, 1, 1);
        table.setKeepTogether(true);
        for (String role : List.of("ผู้ออกเอกสาร", "ผู้พักอาศัย")) {
            PdfPCell cell = cell();
            for (String line : List.of("ลงชื่อ ......................................................", role, "วันที่ ......../......../........")) {
                Paragraph paragraph = text(line, 10.5f, line.equals(role) ? INK : MUTED);
                paragraph.setAlignment(Element.ALIGN_CENTER);
                paragraph.setSpacingAfter(4);
                cell.addElement(paragraph);
            }
            table.addCell(cell);
        }
        return table;
    }
}
