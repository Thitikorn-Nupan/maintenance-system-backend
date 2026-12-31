package com.ttknp.maintenancesystembackendmodify.entities;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/** The last email change of somebody, or the invitation of somebody without a login. The email becomes theirs with the link that was sent there */
@Table(name = "email_changes")
public class EmailChange {

    private Long uid;
    private String email;
    /** Only the hash, so that nobody can confirm an email with what is in the database or its log */
    @Column(value = "token_hash")
    private String tokenHash;
    @Column(value = "sent_at")
    private LocalDateTime sentAt;
    /** null while the link was not used */
    @Column(value = "confirmed_at")
    private LocalDateTime confirmedAt;

    public EmailChange() {
    }

    public EmailChange(Long uid, String email, String tokenHash, LocalDateTime sentAt) {
        this.uid = uid;
        this.email = email;
        this.tokenHash = tokenHash;
        this.sentAt = sentAt;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

}
