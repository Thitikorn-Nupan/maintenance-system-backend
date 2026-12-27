package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;
import java.util.List;

@Table(name = "members")
public class Member {
    @IgnoreGenerateSQL
    private Long mid;
    private String fullname;
    private String gender;
    @Column(value = "m_phone")
    private String mPhone;
    private Date birthday; // Date type can map timestamp type in mysql
    @Column(value = "room_number")
    private String roomNumber; // it will map room_number
    @IgnoreGenerateSQL
    private List<InvoiceDetail> invoicesDetail;

    public Member() {
    }

    public Long getMid() {
        return mid;
    }

    public void setMid(Long mid) {
        this.mid = mid;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getmPhone() {
        return mPhone;
    }

    public void setmPhone(String mPhone) {
        this.mPhone = mPhone;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public List<InvoiceDetail> getInvoicesDetail() {
        return invoicesDetail;
    }

    public void setInvoicesDetail(List<InvoiceDetail> invoicesDetail) {
        this.invoicesDetail = invoicesDetail;
    }
}
