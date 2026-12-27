package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;
/**/

@Table(name = "invoices_detail")
public class InvoiceDetail {

    @IgnoreGenerateSQL
    @Column(value = "iv_id")
    private Long ivId;
    private Float cost;
    private String description;
    @Column(value = "date_start")
    private Date dateStart;
    @Column(value = "date_end")
    private Date dateEnd;

    @IgnoreGenerateSQL
    private Member member;
    private Long mid;
    @IgnoreGenerateSQL
    private Company company;
    private Long cid;
    @IgnoreGenerateSQL
    private Problem problem;
    private Long pid;


    public InvoiceDetail() {
    }

    public Long getIvId() {
        return ivId;
    }

    public void setIvId(Long ivId) {
        this.ivId = ivId;
    }

    public Float getCost() {
        return cost;
    }

    public void setCost(Float cost) {
        this.cost = cost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDateStart() {
        return dateStart;
    }

    public void setDateStart(Date dateStart) {
        this.dateStart = dateStart;
    }

    public Date getDateEnd() {
        return dateEnd;
    }

    public void setDateEnd(Date dateEnd) {
        this.dateEnd = dateEnd;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Problem getProblem() {
        return problem;
    }

    public void setProblem(Problem problem) {
        this.problem = problem;
    }

    public Long getMid() {
        return mid;
    }

    public void setMid(Long mid) {
        this.mid = mid;
    }

    public Long getCid() {
        return cid;
    }

    public void setCid(Long cid) {
        this.cid = cid;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }
}
