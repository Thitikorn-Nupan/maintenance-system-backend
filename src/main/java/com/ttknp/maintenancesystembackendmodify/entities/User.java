package com.ttknp.maintenancesystembackendmodify.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Date;
import java.time.Instant;
import java.util.List;

/** Everybody in the system. A resident without email and password exists for the invoices but can not log in yet */
@Table(name = "users")
public class User {

    @IgnoreGenerateSQL
    private Long id;
    private String fullname;
    private String email;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // never leaves the server, not even encoded
    private String password;
    @IgnoreGenerateSQL // "user" by default in the database. No api changes it
    private String authorities;
    private String gender;
    private Date birthday;
    private String phone;
    @Column(value = "room_number")
    private String roomNumber;
    /** The email that a link was sent to, until it is confirmed. Only filled in for the list of users */
    @IgnoreGenerateSQL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String pendingEmail;
    @IgnoreGenerateSQL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant linkWorksUntil;
    /** line, google. Only filled in for the list of users */
    @IgnoreGenerateSQL
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> socials;

    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAuthorities() {
        return authorities;
    }

    public void setAuthorities(String authorities) {
        this.authorities = authorities;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getPendingEmail() {
        return pendingEmail;
    }

    public void setPendingEmail(String pendingEmail) {
        this.pendingEmail = pendingEmail;
    }

    public Instant getLinkWorksUntil() {
        return linkWorksUntil;
    }

    public void setLinkWorksUntil(Instant linkWorksUntil) {
        this.linkWorksUntil = linkWorksUntil;
    }

    public List<String> getSocials() {
        return socials;
    }

    public void setSocials(List<String> socials) {
        this.socials = socials;
    }
}
