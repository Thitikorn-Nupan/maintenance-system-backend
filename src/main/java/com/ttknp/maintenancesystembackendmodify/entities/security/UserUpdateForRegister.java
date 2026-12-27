package com.ttknp.maintenancesystembackendmodify.entities.security;

public class UserUpdateForRegister {

    private String fullname;
    private String email;
    private String password;
    private String oldPassword;

    public UserUpdateForRegister() {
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

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("UserUpdateForRegister{");
        sb.append("fullname='").append(fullname).append('\'');
        sb.append(", email='").append(email).append('\'');
        sb.append(", password='").append(password).append('\'');
        sb.append(", oldPassword='").append(oldPassword).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
