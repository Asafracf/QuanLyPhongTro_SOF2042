package com.edusys.entity;

import java.util.Date;
import java.util.List;

/**
 * Entity kết hợp dữ liệu từ bảng HoaDon và HoaDonCT
 */
public class HoaDon {
    private String maHD;
    private String customerID;
    private String soPhong;
    private String trangThai;
    private Date ngayThanhToan;
    private String hinhThuc;
    private double tongTien;
    private List<HoaDonCT> danhSachChiTiet; // Thêm danh sách HoaDonCT

    public HoaDon() {
    }

    // Constructor không có danh sách chi tiết hóa đơn
    public HoaDon(String maHD, String customerID, String trangThai, Date ngayThanhToan, String hinhThuc, double tongTien) {
        this.maHD = maHD;
        this.customerID = customerID;
        this.trangThai = trangThai;
        this.ngayThanhToan = ngayThanhToan;
        this.hinhThuc = hinhThuc;
        this.tongTien = tongTien;
    }

    // Constructor có danh sách chi tiết hóa đơn
    public HoaDon(String maHD, String customerID, String trangThai, Date ngayThanhToan, String hinhThuc, double tongTien, List<HoaDonCT> danhSachChiTiet) {
        this.maHD = maHD;
        this.customerID = customerID;
        this.trangThai = trangThai;
        this.ngayThanhToan = ngayThanhToan;
        this.hinhThuc = hinhThuc;
        this.tongTien = tongTien;
        this.danhSachChiTiet = danhSachChiTiet;
    }

    // Getter & Setter
    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getCustomerID() {
        return customerID;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Date getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(Date ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public String getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(String hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public double getTongTien() {
        return tongTien;
    }

    public void setTongTien(double tongTien) {
        this.tongTien = tongTien;
    }

    public String getSoPhong() {
        return soPhong;
    }

    public void setSoPhong(String soPhong) {
        this.soPhong = soPhong;
    }

    public List<HoaDonCT> getDanhSachChiTiet() {
        return danhSachChiTiet;
    }

    public void setDanhSachChiTiet(List<HoaDonCT> danhSachChiTiet) {
        this.danhSachChiTiet = danhSachChiTiet;
    }
}