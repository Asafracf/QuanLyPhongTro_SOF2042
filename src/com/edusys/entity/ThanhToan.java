package com.edusys.entity;

import java.util.Date;

import java.util.Date;

public class ThanhToan {
    private String maTT;
    private String maKH;
    private Date ngayThanhToan;
    private double tongTien;
    private String hinhThuc;
    private String ghiChu;

    public ThanhToan() {}

    public ThanhToan(String maTT, String maKH, Date ngayThanhToan, double tongTien, String hinhThuc, String ghiChu) {
        this.maTT = maTT;
        this.maKH = maKH;
        this.ngayThanhToan = ngayThanhToan;
        this.tongTien = tongTien;
        this.hinhThuc = hinhThuc;
        this.ghiChu = ghiChu;
    }

    public String getMaTT() {
        return maTT;
    }

    public void setMaTT(String maTT) {
        this.maTT = maTT;
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public Date getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(Date ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public double getTongTien() {
        return tongTien;
    }

    public void setTongTien(double tongTien) {
        this.tongTien = tongTien;
    }

    public String getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(String hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
