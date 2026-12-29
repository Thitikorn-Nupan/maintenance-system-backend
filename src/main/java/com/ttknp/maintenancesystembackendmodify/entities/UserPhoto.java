package com.ttknp.maintenancesystembackendmodify.entities;

import org.springframework.data.relational.core.mapping.Table;

/** The profile photo of a user, always a JPEG. In its own table, so that reading the users does not read the pictures */
@Table(name = "users_photos")
public class UserPhoto {

    private Long uid;
    private byte[] photo;

    public UserPhoto() {
    }

    public UserPhoto(Long uid, byte[] photo) {
        this.uid = uid;
        this.photo = photo;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public void setPhoto(byte[] photo) {
        this.photo = photo;
    }

}
