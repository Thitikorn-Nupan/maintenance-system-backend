package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.InvoiceDetailDTO;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@CommonRestAPI(configPath = "/api/invoiceDetail")
public class InvoiceDetailController {

    private final InvoiceDetailDTO invoiceDetailDTO;

    @Autowired
    public InvoiceDetailController(InvoiceDetailDTO invoiceDetailDTO) {
        this.invoiceDetailDTO = invoiceDetailDTO;
    }

    @GetMapping(value = "/selectOneIncludeProblemAndCompanyAndMember",params = "ivId") // For table after choose dropdown
    protected ResponseEntity<InvoiceDetail> selectOneIncludeProblemAndCompanyAndMember(Long ivId) {
        return ResponseEntity.ok(invoiceDetailDTO.findOneIncludeRelation(ivId));
    }


    @PutMapping(value = "/updateOne")
    protected ResponseEntity<Boolean> updateOne(@RequestBody InvoiceDetail invoiceDetail) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(invoiceDetailDTO.editModelByPk(invoiceDetail) > 0);
    }
}
