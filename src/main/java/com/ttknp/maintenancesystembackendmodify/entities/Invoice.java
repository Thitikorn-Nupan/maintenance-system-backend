package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import java.util.Date;

@Table(name = "invoices")
public class Invoice {

    @IgnoreGenerateSQL
    @Column(value = "i_id")
    private Long iId;
    @Column(value = "date_create")
    private Date dateCreate;
    @IgnoreGenerateSQL
    private InvoiceDetail invoiceDetail;
    @Column(value = "iv_id")
    private Long ivId;

    public Invoice() {
    }

    public Long getiId() {
        return iId;
    }

    public void setiId(Long iId) {
        this.iId = iId;
    }

    public Date getDateCreate() {
        return dateCreate;
    }

    public void setDateCreate(Date dateCreate) {
        this.dateCreate = dateCreate;
    }

    public InvoiceDetail getInvoiceDetail() {
        return invoiceDetail;
    }

    public void setInvoiceDetail(InvoiceDetail invoiceDetail) {
        this.invoiceDetail = invoiceDetail;
    }

    public Long getIvId() {
        return ivId;
    }

    public void setIvId(Long ivId) {
        this.ivId = ivId;
    }
}
