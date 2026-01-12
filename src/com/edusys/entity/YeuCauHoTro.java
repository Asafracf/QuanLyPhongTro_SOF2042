/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.entity;

import java.util.Date;

/**
 *
 * @author megal
 */
public class YeuCauHoTro {
    private String maDV;
    private String tenDV;
    private int soLuong;
    private String donViTinh;
    private double donGia;
    private String moTa;
    private String trangThai;

    // Constructor không tham số
    public YeuCauHoTro() {
    }

    // Constructor có tham số
    public YeuCauHoTro(String maDV, String tenDV, int soLuong, String donViTinh, double donGia, String moTa, String trangThai) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.soLuong = soLuong;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    // Getter và Setter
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    // Phương thức toString
    @Override
    public String toString() {
        return "YeuCauHoTro{" +
                "maDV='" + maDV + '\'' +
                ", tenDV='" + tenDV + '\'' +
                ", soLuong=" + soLuong +
                ", donViTinh='" + donViTinh + '\'' +
                ", donGia=" + donGia +
                ", moTa='" + moTa + '\'' +
                ", trangThai='" + trangThai + '\'' +
                '}';
    }
    }