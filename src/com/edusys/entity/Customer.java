package com.edusys.entity;

import java.util.Date;

public class Customer {
    private String customerID;
    private String userID;
    private String maPT;
    private String fullName;
    private String phone;
    private String cmnd;

    public Customer() {
    }

    public Customer(String customerID, String userID, String maPT, String fullName, String phone, String cmnd) {
        this.customerID = customerID;
        this.userID = userID;
        this.maPT = maPT;
        this.fullName = fullName;
        this.phone = phone;
        this.cmnd = cmnd;
    }

    public String getCustomerID() {
        return customerID;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getMaPT() {
        return maPT;
    }

    public void setMaPT(String maPT) {
        this.maPT = maPT;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCmnd() {
        return cmnd;
    }

    public void setCmnd(String cmnd) {
        this.cmnd = cmnd;
    }
}
