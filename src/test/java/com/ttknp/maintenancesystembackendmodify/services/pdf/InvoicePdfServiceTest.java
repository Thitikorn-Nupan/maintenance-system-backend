package com.ttknp.maintenancesystembackendmodify.services.pdf;

import com.lowagie.text.pdf.PdfReader;
import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Member;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvoicePdfServiceTest {

    @Test
    void writesAmountsInThai() {
        assertEquals("ศูนย์บาทถ้วน", ThaiText.baht(0));
        assertEquals("หนึ่งบาทถ้วน", ThaiText.baht(1));
        assertEquals("สิบบาทถ้วน", ThaiText.baht(10));
        assertEquals("สิบเอ็ดบาทถ้วน", ThaiText.baht(11));
        assertEquals("ยี่สิบเอ็ดบาทถ้วน", ThaiText.baht(21));
        assertEquals("หนึ่งร้อยเอ็ดบาทถ้วน", ThaiText.baht(101));
        assertEquals("หกร้อยเก้าสิบเอ็ดบาทถ้วน", ThaiText.baht(691));
        assertEquals("หนึ่งหมื่นสองพันเก้าร้อยบาทถ้วน", ThaiText.baht(12900));
        assertEquals("สองล้านห้าแสนบาทถ้วน", ThaiText.baht(2_500_000));
        assertEquals("สิบเอ็ดล้านเอ็ดบาทถ้วน", ThaiText.baht(11_000_001));
    }

    @Test
    void writesDatesInTheBuddhistYear() {
        assertEquals("27 กรกฎาคม 2568", ThaiText.date(Date.valueOf("2025-07-27")));
        assertEquals("-", ThaiText.date(null));
    }

    @Test
    void createsOnePageForATypicalInvoice() throws Exception {
        byte[] pdf = new InvoicePdfService().create(invoice("สีทาบ้าน TOA 90 กระปุก\r\nอุปกรณ์ ทาสีบ้าน 10 ชิ้น\r\nค่าแรงช่าง 500 บาทต่อคน\r\n"));
        Files.write(Path.of("target", "invoice-sample.pdf"), pdf);
        assertEquals(1, new PdfReader(pdf).getNumberOfPages());
    }

    @Test
    void continuesALongDescriptionOnMorePages() throws Exception {
        String longLine = "ค่าแรงช่างปูนและค่าเช่าเครื่องผสมปูนสำหรับงานซ่อมพื้นห้องน้ำชั้นสองรวมค่าขนส่งวัสดุก่อสร้างและค่าน้ำดื่มสำหรับช่างทุกคนตลอดระยะเวลาการทำงาน\n";
        byte[] pdf = new InvoicePdfService().create(invoice(longLine.repeat(30)));
        Files.write(Path.of("target", "invoice-long.pdf"), pdf);
        assertTrue(new PdfReader(pdf).getNumberOfPages() > 1);
    }

    @Test
    void toleratesMissingValues() throws Exception {
        Invoice invoice = invoice(null);
        invoice.setDateCreate(null);
        invoice.getInvoiceDetail().setCost(null);
        invoice.getInvoiceDetail().setDateEnd(null);
        invoice.getInvoiceDetail().getMember().setFullname(null);
        assertTrue(new InvoicePdfService().create(invoice).length > 0);
    }

    private static Invoice invoice(String description) {
        Member member = new Member();
        member.setFullname("ณัฐวุฒิ ตั้งใจดี");
        member.setRoomNumber("7/16");
        member.setmPhone("0600000002");
        Company company = new Company();
        company.setName("Buatong Service 24/7 hours");
        company.setAddress("101/101 Siriphong Road Samranrat Bangkok 10200");
        company.setcPhone("0632221111");
        Problem problem = new Problem();
        problem.setType("Paint work");
        InvoiceDetail detail = new InvoiceDetail();
        detail.setCost(12900f);
        detail.setDescription(description);
        detail.setDateStart(Date.valueOf("2024-10-10"));
        detail.setDateEnd(Date.valueOf("2024-10-12"));
        detail.setMember(member);
        detail.setCompany(company);
        detail.setProblem(problem);
        Invoice invoice = new Invoice();
        invoice.setiId(1L);
        invoice.setDateCreate(Date.valueOf("2024-10-31"));
        invoice.setInvoiceDetail(detail);
        return invoice;
    }
}
