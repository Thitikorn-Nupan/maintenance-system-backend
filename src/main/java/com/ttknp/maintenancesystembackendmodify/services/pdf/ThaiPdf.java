package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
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
import org.springframework.core.io.ClassPathResource;

import java.awt.Color;
import java.io.IOException;

/** The look that all PDF documents of the system share */
abstract class ThaiPdf {

    static final Color INK = new Color(0x24, 0x3d, 0x35);
    static final Color MUTED = new Color(0x5f, 0x6f, 0x66);
    static final Color LINE = new Color(0xdc, 0xe3, 0xdc);
    static final Color TINT = new Color(0xf1, 0xf5, 0xee);
    static final float MARGIN = 48;

    private final BaseFont baseFont;
    private final byte[] logo;

    ThaiPdf() throws IOException {
        // Without it Thai vowels and tone marks are drawn on top of each other
        if (!LayoutProcessor.isEnabled()) {
            LayoutProcessor.enableKernLiga();
            LayoutProcessor.setWriteActualText(); // keeps the text searchable
        }
        baseFont = BaseFont.createFont("pdf/Mitr-Medium.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        logo = new ClassPathResource("pdf/logo.png").getContentAsByteArray();
    }

    /** The logo on the left, the name of the document and the facts about it on the right */
    final PdfPTable header(String thai, String english, String... facts) {
        PdfPTable table = table(0, 1, 7.5f, 6.5f);
        Image image;
        try {
            image = Image.getInstance(logo);
        } catch (IOException exception) {
            throw new IllegalStateException("The logo can not be read", exception);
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
        title.addElement(right(text(thai, 20, INK)));
        title.addElement(right(text(english, 10, MUTED)));
        for (String fact : facts) {
            title.addElement(right(text(fact, 11, INK)));
        }
        table.addCell(title);
        // the logo column is narrower than the grid needs, so give it a fixed share
        table.setWidths(new float[]{1.2f, 6.8f, 7});
        return table;
    }

    static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    final PdfPTable table(float spacingBefore, float... widths) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingBefore(spacingBefore);
        return table;
    }

    static PdfPCell cell() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0);
        return cell;
    }

    final Paragraph label(String thai, String english) {
        return text(thai + "  " + english, 9, MUTED);
    }

    final Paragraph text(String value, float size, Color color) {
        Chunk chunk = new Chunk(value, new Font(baseFont, size, Font.NORMAL, color));
        chunk.setSplitCharacter(new ThaiText.WordBreaks());
        return new Paragraph(size * 1.55f, chunk); // tall leading leaves room for stacked Thai marks
    }

    static Paragraph right(Paragraph paragraph) {
        paragraph.setAlignment(Element.ALIGN_RIGHT);
        return paragraph;
    }

    final class Footer extends PdfPageEventHelper {

        private final String name;

        Footer(String name) {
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
