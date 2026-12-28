package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@CommonRestAPI(configPath = "/api/invoice")
public class InvoiceController {

    private final InvoiceDTO invoiceDTO;

    @Autowired
    public InvoiceController(InvoiceDTO invoiceDTO) {
        this.invoiceDTO = invoiceDTO;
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
