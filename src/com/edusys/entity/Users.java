package com.edusys.entity;

public class Users {
    private String userID;

    private String password;
    private boolean role; // Sửa từ String thành boolean
    private String email;

    public Users() {}

    public Users(String userID, String password, boolean role, String email) {
        this.userID = userID;

        this.password = password;
        this.role = role;
        this.email = email;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRole() {  // Thay đổi từ getVaiTro() -> isRole()
        return role;
    }

    public void setRole(boolean role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
