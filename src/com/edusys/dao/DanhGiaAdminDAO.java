/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.dao;

/**
 *
 * @author Phat Dat
 */
import com.edusys.entity.DanhGiaAdmin;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

public class DanhGiaAdminDAO {
    public void insert(DanhGiaAdmin dg) {
        String sql = "INSERT INTO DanhGia (CustomerID, MaPT, SoSao, NhanXet, NgayDanhGia) VALUES (?, ?, ?, ?, ?)";
        XJdbc.update(sql, dg.getCustomerID(), dg.getMaPT(), dg.getSoSao(), dg.getNhanXet(), dg.getNgayDanhGia());
    }

    public void update(DanhGiaAdmin dg) {
        String sql = "UPDATE DanhGia SET SoSao=?, NhanXet=?, NgayDanhGia=? WHERE MaDG=?";
        XJdbc.update(sql, dg.getSoSao(), dg.getNhanXet(), dg.getNgayDanhGia(), dg.getMaDG());
    }

    public void delete(int maDG) {
        String sql = "DELETE FROM DanhGia WHERE MaDG=?";
        XJdbc.update(sql, maDG);
    }

    public List<DanhGiaAdmin> selectAll() {
        String sql = "SELECT * FROM DanhGia";
        return selectBySql(sql);
    }

    public DanhGiaAdmin selectById(int maDG) {
        String sql = "SELECT * FROM DanhGia WHERE MaDG=?";
        List<DanhGiaAdmin> list = selectBySql(sql, maDG);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<DanhGiaAdmin> selectBySql(String sql, Object... args) {
        List<DanhGiaAdmin> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                DanhGiaAdmin dg = new DanhGiaAdmin(
                    rs.getInt("MaDG"),
                    rs.getString("CustomerID"),
                    rs.getString("MaPT"),
                    rs.getInt("SoSao"),
                    rs.getString("NhanXet"),
                    rs.getDate("NgayDanhGia") 
                );
                list.add(dg);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}


