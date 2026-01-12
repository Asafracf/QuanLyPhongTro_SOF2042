package com.edusys.entity;

import java.util.Date;

public class HopDongThue {
    private String maHDT;
    private String userID;
    private String customerID;
    private Date ngayTao;
    private double tiencoc;
    private String trangThai;

    public HopDongThue() {
    }

    public HopDongThue(String maHDT, String userID, String customerID, Date ngayTao, double tiencoc, String trangThai) {
        this.maHDT = maHDT;
        this.userID = userID;
        this.customerID = customerID;
        this.ngayTao = ngayTao;
        this.tiencoc = tiencoc;
        this.trangThai = trangThai;
    }

    // Getter và Setter
    public String getMaHDT() {
        return maHDT;
    }

    public void setMaHDT(String maHDT) {
        this.maHDT = maHDT;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public Date getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Date ngayTao) {
        this.ngayTao = ngayTao;
    }

    public double getTienCoc() {
        return tiencoc;
    }

    public void setTienCoc(double tiencoc) {
        this.tiencoc = tiencoc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
