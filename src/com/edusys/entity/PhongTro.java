package com.edusys.entity;

import com.edusys.utils.XDate;
import java.util.Date;

public class PhongTro {
    private String maPT;
    private String idPhong;
    private String trangThaiThue;
    private int soNguoiThue;

    public PhongTro() {
    }

    public PhongTro(String maPT, String idPhong, String trangThaiThue, int soNguoiThue) {
        this.maPT = maPT;
        this.idPhong = idPhong;
        this.trangThaiThue = trangThaiThue;
        this.soNguoiThue = soNguoiThue;
    }

    public String getMaPT() {
        return maPT;
    }

    public void setMaPT(String maPT) {
        this.maPT = maPT;
    }

    public String getIdPhong() {
        return idPhong;
    }

    public void setIdPhong(String idPhong) {
        this.idPhong = idPhong;
    }

    public String getTrangThaiThue() {
        return trangThaiThue;
    }

    public void setTrangThaiThue(String trangThaiThue) {
        this.trangThaiThue = trangThaiThue;
    }

    public int getSoNguoiThue() {
        return soNguoiThue;
    }

    public void setSoNguoiThue(int soNguoiThue) {
        this.soNguoiThue = soNguoiThue;
    }
}

