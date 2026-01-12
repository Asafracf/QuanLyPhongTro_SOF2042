package com.edusys.entity;

public class DSPhongTro {
    private String idPhong;
    private String diaChi;
    private String moTa;
    private String trangThai;
    private String maKhu;
    private String dienTich;
    private double tienPhong;

    public DSPhongTro() {
    }

    public DSPhongTro(String idPhong, String diaChi, String moTa, String trangThai, String maKhu, String dienTich, double tienPhong) {
        this.idPhong = idPhong;
        this.diaChi = diaChi;
        this.moTa = moTa;
        this.trangThai = trangThai;
        this.maKhu = maKhu;
        this.dienTich = dienTich;
        this.tienPhong = tienPhong;
    }

    public String getIdPhong() {
        return idPhong;
    }

    public void setIdPhong(String idPhong) {
        this.idPhong = idPhong;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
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

    public String getMaKhu() {
        return maKhu;
    }

    public void setMaKhu(String maKhu) {
        this.maKhu = maKhu;
    }

    public String getDienTich() {
        return dienTich;
    }

    public void setDienTich(String dienTich) {
        this.dienTich = dienTich;
    }

    public double getTienPhong() {
        return tienPhong;
    }

    public void setTienPhong(double tienPhong) {
        this.tienPhong = tienPhong;
    }
}
