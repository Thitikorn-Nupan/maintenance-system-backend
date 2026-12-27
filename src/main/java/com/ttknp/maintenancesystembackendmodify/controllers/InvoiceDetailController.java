package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDTO;
import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDetailDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import com.ttknp.maintenancesystembackendmodify.services.pdf.InvoicePdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@CommonRestAPI(configPath = "/api/invoiceDetail")
public class InvoiceDetailController {

    private final InvoiceDetailDTO invoiceDetailDTO;
    private final InvoiceDTO invoiceDTO;
    private final InvoicePdfService invoicePdfService;

    @Autowired
    public InvoiceDetailController(InvoiceDetailDTO invoiceDetailDTO, InvoiceDTO invoiceDTO, InvoicePdfService invoicePdfService) {
        this.invoiceDetailDTO = invoiceDetailDTO;
        this.invoiceDTO = invoiceDTO;
        this.invoicePdfService = invoicePdfService;
    }

    @GetMapping(value = "/selectOneIncludeProblemAndCompanyAndMember",params = "ivId") // For table after choose dropdown
    protected ResponseEntity<InvoiceDetail> selectOneIncludeProblemAndCompanyAndMember(Long ivId) {
        return ResponseEntity.ok(invoiceDetailDTO.findOneIncludeRelation(ivId));
    }

    @GetMapping(value = "/pdf",params = "ivId") // For preview, print and download on ui
    protected ResponseEntity<byte[]> pdf(Long ivId) {
        Invoice invoice = invoiceDTO.findOneIncludeRelationByIvId(ivId);
        if (invoice.getInvoiceDetail() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"invoice-" + invoice.getiId() + ".pdf\"")
                .body(invoicePdfService.create(invoice));
    }

    @PutMapping(value = "/updateOne")
    protected ResponseEntity<Boolean> updateOne(@RequestBody InvoiceDetail invoiceDetail) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(invoiceDetailDTO.editModelByPk(invoiceDetail) > 0);
    }
}
