package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

@Table(name = "companies")
public class Company {
    @IgnoreGenerateSQL
    private Long cid;
    private String name;
    private String address;
    @Column(value = "c_phone")
    private String cPhone;
    @IgnoreGenerateSQL
    private List<InvoiceDetail> invoicesDetail;
    /** The types of work this company does */
    @IgnoreGenerateSQL
    private List<Problem> problems;

    public Company() {
    }

    public Long getCid() {
        return cid;
    }

    public void setCid(Long cid) {
        this.cid = cid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getcPhone() {
        return cPhone;
    }

    public void setcPhone(String cPhone) {
        this.cPhone = cPhone;
    }

    public List<Problem> getProblems() {
        return problems;
    }

    public void setProblems(List<Problem> problems) {
        this.problems = problems;
    }

    public List<InvoiceDetail> getInvoicesDetail() {
        return invoicesDetail;
    }

    public void setInvoicesDetail(List<InvoiceDetail> invoicesDetail) {
        this.invoicesDetail = invoicesDetail;
    }

}
