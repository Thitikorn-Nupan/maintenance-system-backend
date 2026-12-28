package com.ttknp.maintenancesystembackendmodify.entities;

import org.springframework.data.relational.core.mapping.Table;

/** One type of work that a company does */
@Table(name = "companies_problems")
public class CompanyProblem {

    private Long cid;
    private Long pid;

    public CompanyProblem() {
    }

    public CompanyProblem(Long cid, Long pid) {
        this.cid = cid;
        this.pid = pid;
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
