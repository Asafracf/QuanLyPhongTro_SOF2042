/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.entity;

/**
 *
 * @author Phat Dat
 */
import java.util.Date;

public class DanhGiaAdmin {
    private int maDG;
    private String customerID;
    private String maPT;
    private int soSao;
    private String nhanXet;
    private Date ngayDanhGia; 

    public DanhGiaAdmin() {}

    public DanhGiaAdmin(int maDG, String customerID, String maPT, int soSao, String nhanXet, Date ngayDanhGia) {
        this.maDG = maDG;
        this.customerID = customerID;
        this.maPT = maPT;
        this.soSao = soSao;
        this.nhanXet = nhanXet;
        this.ngayDanhGia = ngayDanhGia;
    }

    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }

    public String getCustomerID() { return customerID; }
    public void setCustomerID(String customerID) { this.customerID = customerID; }

    public String getMaPT() { return maPT; }
    public void setMaPT(String maPT) { this.maPT = maPT; }

    public int getSoSao() { return soSao; }
    public void setSoSao(int soSao) { this.soSao = soSao; }

    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }

    public Date getNgayDanhGia() { return ngayDanhGia; }
    public void setNgayDanhGia(Date ngayDanhGia) { this.ngayDanhGia = ngayDanhGia; }
}


