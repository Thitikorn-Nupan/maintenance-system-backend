package com.ttknp.maintenancesystembackendmodify.entities;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/** Somebody who signed up, and did not open the link in the email yet. They become a user with it */
@Table(name = "sign_ups")
public class SignUp {

    private String email;
    private String fullname;
    /** Only the hash, like in EmailChange */
    @Column(value = "token_hash")
    private String tokenHash;
    @Column(value = "sent_at")
    private LocalDateTime sentAt;
    @Column(value = "sent_count")
    private Integer sentCount;

    public SignUp() {
    }

    public SignUp(String email, String fullname, String tokenHash, LocalDateTime sentAt, Integer sentCount) {
        this.email = email;
        this.fullname = fullname;
        this.tokenHash = tokenHash;
        this.sentAt = sentAt;
        this.sentCount = sentCount;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public Integer getSentCount() {
        return sentCount;
    }

    public void setSentCount(Integer sentCount) {
        this.sentCount = sentCount;
    }

}
