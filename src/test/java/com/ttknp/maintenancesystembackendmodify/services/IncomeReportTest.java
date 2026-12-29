package com.ttknp.maintenancesystembackendmodify.services;

import com.lowagie.text.pdf.PdfReader;
import com.ttknp.maintenancesystembackendmodify.entities.*;
import com.ttknp.maintenancesystembackendmodify.services.excel.IncomeReportExcelService;
import com.ttknp.maintenancesystembackendmodify.services.pdf.IncomeReportPdfService;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncomeReportTest {

    private final IncomeReport report = new IncomeReport(null, null, null, List.of(
            invoice(3, "2026-02-01", 700f, "Wood work", "B"),
            invoice(1, "2025-12-31", 12900f, "Paint work", "A"),
            invoice(2, "2026-02-28", 1000f, "Wood work", "A")));

    @Test
    void addsUp() {
        assertEquals(14600, report.total());
        assertEquals(4867, report.average());
        assertEquals(List.of(1L, 3L, 2L), report.invoices().stream().map(Invoice::getiId).toList());
        assertEquals(List.of(new IncomeReport.Line<>(YearMonth.of(2025, 12), 1, 12900), new IncomeReport.Line<>(YearMonth.of(2026, 2), 2, 1700)), report.byMonth());
        assertEquals(List.of(new IncomeReport.Line<>("Paint work", 1, 12900), new IncomeReport.Line<>("Wood work", 2, 1700)), report.byType());
        assertEquals(List.of(new IncomeReport.Line<>("A", 2, 13900), new IncomeReport.Line<>("B", 1, 700)), report.byCompany());
    }

    @Test
    void theExcelFileHoldsRealDatesAndNumbers() throws Exception {
        byte[] excel = new IncomeReportExcelService().create(report);
        Files.write(Path.of("target", "income-report.xlsx"), excel);
        try (ReadableWorkbook workbook = new ReadableWorkbook(new ByteArrayInputStream(excel))) {
            assertEquals(List.of("Invoices", "By month", "By type of work", "By company"), workbook.getSheets().map(sheet -> sheet.getName()).toList());
            List<Row> rows = workbook.getFirstSheet().read();
            assertEquals(4, rows.size());
            assertEquals("Invoice", rows.get(0).getCellText(0));
            Row first = rows.get(1);
            assertEquals(LocalDate.of(2025, 12, 31), first.getCellAsDate(1).orElseThrow().toLocalDate());
            assertEquals("7/16", first.getCellAsString(3).orElseThrow());
            assertEquals("0600000002", first.getCellAsString(4).orElseThrow()); // a number would lose the 0
            assertEquals("สีทาบ้าน 90 กระปุก, ค่าแรงช่าง", first.getCellAsString(10).orElseThrow());
            assertEquals(new BigDecimal(12900), first.getCellAsNumber(11).orElseThrow());
        }
    }

    @Test
    void thePdfRunsOverToMorePages() throws Exception {
        List<Invoice> many = new ArrayList<>();
        for (int i = 1; i <= 120; i++) {
            many.add(invoice(i, "2026-%02d-15".formatted(i % 12 + 1), 1000f * i, i % 2 == 0 ? "Paint work" : "Wood work", "Buatong Service 24/7 hours"));
        }
        byte[] pdf = new IncomeReportPdfService().create(new IncomeReport(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), null, many));
        Files.write(Path.of("target", "income-report-long.pdf"), pdf);
        assertTrue(new PdfReader(pdf).getNumberOfPages() > 3);
    }

    @Test
    void toleratesNothingAndMissingValues() throws Exception {
        Invoice bare = invoice(1, "2026-01-01", null, null, null);
        bare.setDateCreate(null);
        bare.getInvoiceDetail().setDescription(null);
        bare.getInvoiceDetail().setDateEnd(null);
        for (IncomeReport unusual : List.of(new IncomeReport(null, null, "Wood work", List.of()), new IncomeReport(null, null, null, List.of(bare)))) {
            assertTrue(new IncomeReportPdfService().create(unusual).length > 0);
            assertTrue(new IncomeReportExcelService().create(unusual).length > 0);
        }
    }

    private static Invoice invoice(long id, String day, Float cost, String type, String companyName) {
        User user = new User();
        user.setFullname("ณัฐวุฒิ ตั้งใจดี");
        user.setRoomNumber("7/16");
        user.setPhone("0600000002");
        Company company = new Company();
        company.setName(companyName);
        Problem problem = new Problem();
        problem.setType(type);
        InvoiceDetail detail = new InvoiceDetail();
        detail.setCost(cost);
        detail.setDescription("สีทาบ้าน 90 กระปุก\r\n\r\nค่าแรงช่าง\r\n");
        detail.setDateStart(Date.valueOf(day));
        detail.setDateEnd(Date.valueOf(day));
        detail.setUser(user);
        detail.setCompany(company);
        detail.setProblem(problem);
        Invoice invoice = new Invoice();
        invoice.setiId(id);
        invoice.setDateCreate(Date.valueOf(day));
        invoice.setInvoiceDetail(detail);
        return invoice;
    }
}
