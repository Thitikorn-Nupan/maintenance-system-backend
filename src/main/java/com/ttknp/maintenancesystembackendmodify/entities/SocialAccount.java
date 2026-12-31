package com.ttknp.maintenancesystembackendmodify.entities;

import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.IgnoreGenerateSQL;
import org.springframework.data.relational.core.mapping.Table;

/** A LINE or Google account that a user logs in with. The subject is the id that LINE or Google has for them */
@Table(name = "users_social")
public class SocialAccount {

    @IgnoreGenerateSQL
    private Long id;
    private Long uid;
    private String provider;
    private String subject;

    public SocialAccount() {
    }

    public SocialAccount(Long uid, String provider, String subject) {
        this.uid = uid;
        this.provider = provider;
        this.subject = subject;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

}
