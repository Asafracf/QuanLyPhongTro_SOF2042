/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.dao;

/**
 *
 * @author Phat Dat
 */


import com.edusys.entity.KhachThanhToan;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KhachThanhToanDAO {
    public List<KhachThanhToan> selectByUserID(String userID) {
        String sql = "SELECT * FROM HoaDonCT WHERE UserID = ?";
        return this.selectBySQL(sql, userID);
    }

    protected List<KhachThanhToan> selectBySQL(String sql, Object... args) {
        List<KhachThanhToan> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                KhachThanhToan entity = new KhachThanhToan();
                entity.setMaCTHD(rs.getString("MaCTHD"));
                entity.setMaHD(rs.getString("MaHD"));
                entity.setMaDV(rs.getString("MaDV"));
                entity.setTenDV(rs.getString("TenDV"));
                entity.setMoTa(rs.getString("MoTa"));
                entity.setSoLuong(rs.getInt("SoLuong"));
                entity.setDonGia(rs.getDouble("DonGia"));
                entity.setTongTien(rs.getDouble("TongTien"));
                entity.setUserID(rs.getString("UserID"));
                list.add(entity);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
