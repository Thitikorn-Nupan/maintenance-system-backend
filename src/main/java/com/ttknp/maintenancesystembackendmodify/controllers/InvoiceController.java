package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import com.ttknp.maintenancesystembackendmodify.services.excel.IncomeReportExcelService;
import com.ttknp.maintenancesystembackendmodify.services.pdf.IncomeReportPdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

@CommonRestAPI(configPath = "/api/invoice")
public class InvoiceController {

    private static final MediaType EXCEL = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final InvoiceDTO invoiceDTO;
    private final IncomeReportPdfService incomeReportPdfService;
    private final IncomeReportExcelService incomeReportExcelService;

    @Autowired
    public InvoiceController(InvoiceDTO invoiceDTO, IncomeReportPdfService incomeReportPdfService, IncomeReportExcelService incomeReportExcelService) {
        this.invoiceDTO = invoiceDTO;
        this.incomeReportPdfService = incomeReportPdfService;
        this.incomeReportExcelService = incomeReportExcelService;
    }

    @GetMapping(value = "/selectAll")
    protected ResponseEntity<List<Invoice>> selectAll() {
        return ResponseEntity.ok(invoiceDTO.findAll());
    }

    @GetMapping(value = "/selectAllIncludeInvoicesDetailAndProblemAndCompanyAndMember")
    protected ResponseEntity<List<Invoice>> selectAllIncludeInvoicesDetailAndProblemAndCompanyAndMember() {
        return ResponseEntity.ok(invoiceDTO.findAllIncludeRelation());
    }

    /** Invoices of the resident who is logged in. The account comes from the token, so nobody can ask for those of someone else */
    @GetMapping(value = "/selectAllMine")
    protected ResponseEntity<List<Invoice>> selectAllMine(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(invoiceDTO.findAllIncludeRelationByUserId(user.getId()));
    }

    @GetMapping(value = "/selectOneIncludeInvoicesDetailAndProblemAndCompanyAndMember",params = "iId") // For table after choose dropdown
    protected ResponseEntity<Invoice> selectOneIncludeProblemAndCompanyAndMember(Long iId) {
        return ResponseEntity.ok(invoiceDTO.findOneIncludeRelation(iId));
    }

    /** For preview, print and download on ui. Without dates and type it is about everything */
    @GetMapping(value = "/income/pdf")
    protected ResponseEntity<byte[]> incomePdf(@DateTimeFormat(iso = ISO.DATE) LocalDate from, @DateTimeFormat(iso = ISO.DATE) LocalDate to, Long pid) {
        return file(MediaType.APPLICATION_PDF, "pdf", from, to, incomeReportPdfService.create(invoiceDTO.findIncome(from, to, pid)));
    }

    /** For preview and download on ui, with the same choices as the pdf */
    @GetMapping(value = "/income/excel")
    protected ResponseEntity<byte[]> incomeExcel(@DateTimeFormat(iso = ISO.DATE) LocalDate from, @DateTimeFormat(iso = ISO.DATE) LocalDate to, Long pid) {
        return file(EXCEL, "xlsx", from, to, incomeReportExcelService.create(invoiceDTO.findIncome(from, to, pid)));
    }

    private static ResponseEntity<byte[]> file(MediaType type, String extension, LocalDate from, LocalDate to, byte[] content) {
        String period = (from == null ? "" : "-from-" + from) + (to == null ? "" : "-to-" + to);
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"income-report" + period + "." + extension + "\"")
                .body(content);
    }

    @PostMapping(value = "/insertOne")
    public ResponseEntity<Boolean> insertOne(@RequestBody Invoice invoice) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(invoiceDTO.saveModel(invoice) > 0);
    }

    @DeleteMapping(value = "/deleteOne",params = "iId")
    public ResponseEntity<Boolean> deleteOne(Long iId) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(invoiceDTO.removeModelByPk(iId) > 0);
    }
}
