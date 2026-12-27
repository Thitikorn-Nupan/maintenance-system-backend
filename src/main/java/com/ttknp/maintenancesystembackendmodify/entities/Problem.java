package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Table;

import java.util.List;


@Table(name = "problems")
public class Problem {
    @IgnoreGenerateSQL
    private Long pid;
    private String type;
    @IgnoreGenerateSQL
    private List<InvoiceDetail> invoicesDetail;

    public Problem() {
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<InvoiceDetail> getInvoicesDetail() {
        return invoicesDetail;
    }

    public void setInvoicesDetail(List<InvoiceDetail> invoicesDetail) {
        this.invoicesDetail = invoicesDetail;
    }


}
