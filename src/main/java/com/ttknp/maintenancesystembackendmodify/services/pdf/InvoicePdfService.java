package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.LayoutProcessor;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Member;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** Draws one invoice as an A4 PDF */
@Service
public class InvoicePdfService {

    private static final Color INK = new Color(0x24, 0x3d, 0x35);
    private static final Color MUTED = new Color(0x5f, 0x6f, 0x66);
    private static final Color LINE = new Color(0xdc, 0xe3, 0xdc);
    private static final Color TINT = new Color(0xf1, 0xf5, 0xee);
    private static final float MARGIN = 48;

    private final BaseFont baseFont;
    private final byte[] logo;

    public InvoicePdfService() throws IOException {
        // Without it Thai vowels and tone marks are drawn on top of each other
        if (!LayoutProcessor.isEnabled()) {
            LayoutProcessor.enableKernLiga();
            LayoutProcessor.setWriteActualText(); // keeps the text searchable
        }
        baseFont = BaseFont.createFont("pdf/Mitr-Medium.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        logo = new ClassPathResource("pdf/logo.png").getContentAsByteArray();
    }

    public byte[] create(Invoice invoice) {
        InvoiceDetail detail = invoice.getInvoiceDetail();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, MARGIN, MARGIN, MARGIN, 64);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        writer.setPageEvent(new Footer("ใบแจ้งค่าใช้จ่ายเลขที่ " + invoice.getiId()));
        document.addTitle("Invoice " + invoice.getiId());
        document.open();
        document.add(header(invoice));
        document.add(people(detail));
        document.add(job(detail));
        document.add(items(detail.getDescription()));
        document.add(total(detail.getCost()));
        document.add(signatures());
        document.close();
        return out.toByteArray();
    }

    private PdfPTable header(Invoice invoice) {
        PdfPTable table = table(0, 1, 7.5f, 6.5f);
        Image image;
        try {
            image = Image.getInstance(logo);
        } catch (IOException exception) {
            throw new IllegalStateException("The invoice logo can not be read", exception);
        }
        image.scaleToFit(40, 40);
        PdfPCell logoCell = new PdfPCell(image);
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(logoCell);

        PdfPCell system = cell();
        system.setPaddingLeft(12);
        system.setVerticalAlignment(Element.ALIGN_MIDDLE);
        system.addElement(text("Maintenance System", 14, INK));
        system.addElement(text("ระบบแจ้งซ่อมบำรุงหอพัก", 9, MUTED));
        table.addCell(system);

        PdfPCell title = cell();
        title.addElement(right(text("ใบแจ้งค่าใช้จ่าย", 20, INK)));
        title.addElement(right(text("Invoice", 10, MUTED)));
        title.addElement(right(text("เลขที่ " + invoice.getiId(), 11, INK)));
        title.addElement(right(text("วันที่ " + ThaiText.date(invoice.getDateCreate()), 11, INK)));
        table.addCell(title);
        // the logo column is narrower than the grid needs, so give it a fixed share
        table.setWidths(new float[]{1.2f, 6.8f, 7});
        return table;
    }

    private PdfPTable people(InvoiceDetail detail) {
        Member member = detail.getMember();
        Company company = detail.getCompany();
        PdfPTable table = table(22, 1, 1);

        PdfPCell resident = cell();
        resident.setPaddingRight(16);
        resident.addElement(label("ผู้พักอาศัย", "Resident"));
        resident.addElement(text(orDash(member.getFullname()), 13, INK));
        resident.addElement(text("ห้อง " + orDash(member.getRoomNumber()), 10.5f, INK));
        resident.addElement(text("โทร. " + orDash(member.getmPhone()), 10.5f, INK));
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

    private static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private PdfPTable table(float spacingBefore, float... widths) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingBefore(spacingBefore);
        return table;
    }

    private static PdfPCell cell() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0);
        return cell;
    }

    private Paragraph label(String thai, String english) {
        return text(thai + "  " + english, 9, MUTED);
    }

    private Paragraph text(String value, float size, Color color) {
        Chunk chunk = new Chunk(value, new Font(baseFont, size, Font.NORMAL, color));
        chunk.setSplitCharacter(new ThaiText.WordBreaks());
        return new Paragraph(size * 1.55f, chunk); // tall leading leaves room for stacked Thai marks
    }

    private static Paragraph right(Paragraph paragraph) {
        paragraph.setAlignment(Element.ALIGN_RIGHT);
        return paragraph;
    }

    private class Footer extends PdfPageEventHelper {

        private final String name;

        private Footer(String name) {
            this.name = name;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Font font = new Font(baseFont, 8.5f, Font.NORMAL, MUTED);
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_LEFT, new Phrase(name, font), document.left(), 34, 0);
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_RIGHT, new Phrase("หน้า " + writer.getPageNumber(), font), document.right(), 34, 0);
        }
    }
}
