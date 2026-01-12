package com.edusys.entity;

public class DichVu {
    private String maDV;
    private String tenDV;
    private int soLuong;
    private String donViTinh;
    private double donGia;
    private String moTa;
    private String trangThai;
    private String customerID;
    private String userID;
    private String maPT;
    private double tongTien; // Thêm thuộc tính tổng tiền

    // Constructor không tham số
    public DichVu() {
    }

    // Constructor đầy đủ tham số
    public DichVu(String maDV, String tenDV, int soLuong, String donViTinh, double donGia,
                   String moTa, String trangThai, String customerID, String userID, String maPT, double tongTien) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.soLuong = soLuong;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.moTa = moTa;
        this.trangThai = trangThai;
        this.customerID = customerID;
        this.userID = userID;
        this.maPT = maPT;
        this.tongTien = tongTien; // Tính tổng tiền khi khởi tạo
    }

    public DichVu(String maDV, String tenDV, int soLuong, String donViTinh, double donGia, String moTa, String trangThai) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.soLuong = soLuong;
        this.donViTinh = donViTinh;
        this.donGia = donGia;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    // Getters and Setters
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
        tinhTongTien(); // Cập nhật tổng tiền khi số lượng thay đổi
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
        tinhTongTien(); // Cập nhật tổng tiền khi đơn giá thay đổi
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

    public double getTongTien() {
        return tongTien;
    }
    public void setTongTien(double tongTien) {
        this.tongTien = tongTien;
    }
    // Phương thức tính tổng tiền
    private void tinhTongTien() {
        this.tongTien = this.soLuong * this.donGia;
    }

    @Override
    public String toString() {
        return "DichVu{" +
                "maDV='" + maDV + '\'' +
                ", tenDV='" + tenDV + '\'' +
                ", soLuong=" + soLuong +
                ", donViTinh='" + donViTinh + '\'' +
                ", donGia=" + donGia +
                ", moTa='" + moTa + '\'' +
                ", trangThai='" + trangThai + '\'' +
                ", customerID='" + customerID + '\'' +
                ", userID='" + userID + '\'' +
                ", maPT='" + maPT + '\'' +
                ", tongTien=" + tongTien +
                '}';
    }
}
