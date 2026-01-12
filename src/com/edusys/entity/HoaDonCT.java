package com.edusys.entity;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
public class HoaDonCT {
    private int maCTHD;
    private String maHD;
    private String userID;
    private String maDV;
    private String tenDV;
    private int soLuong;
    private String donViTinh;
    private double donGia;
    private String trangThai;
    private double tongTien;
    private String moTa;

    public HoaDonCT() {
    }

    public HoaDonCT(int maCTHD, String maHD, String userID, String maDV, String tenDV, int soLuong, String donViTinh, double donGia, String trangThai, double tongTien, String moTa) {
        this.maCTHD = maCTHD;
        this.maHD = maHD;
        this.userID = userID;
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.soLuong = soLuong;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.trangThai = trangThai;
        this.tongTien = tongTien;
        this.moTa = moTa;
    }

    public int getMaCTHD() {
        return maCTHD;
    }

    public void setMaCTHD(int maCTHD) {
        this.maCTHD = maCTHD;
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getMaDV() {
        return maDV;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public void setTongTien(double tongTien) {
        this.tongTien = tongTien;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public double getTongTien() {
        return tongTien;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    @Override
    public String toString() {
        return "HoaDonCT{" +
                "maCTHD=" + getMaCTHD() +
                ", maHD='" + getMaHD() + '\'' +
                ", userID='" + getUserID() + '\'' +
                ", maDV='" + getMaDV() + '\'' +
                ", tenDV='" + getTenDV() + '\'' +
                ", soLuong=" + getSoLuong() +
                ", donViTinh='" + getDonViTinh() + '\'' +
                ", donGia=" + getDonGia() +
                ", trangThai='" + getTrangThai() + '\'' +
                ", tongTien=" + getTongTien() +
                ", moTa='" + getMoTa() + '\'' +
                '}';
    }
}

