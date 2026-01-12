/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.dao;

import com.edusys.entity.HoaDonCT;
import com.edusys.utils.XJdbc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO cho HoaDonCT - Chi tiết hóa đơn
 */
public class HoaDonCTDAO extends EduSysDAO<HoaDonCT, Integer> { // Thay đổi từ String sang Integer vì MaCTHD là số

    @Override
    public void insert(HoaDonCT entity) {
        String sql = "INSERT INTO HoaDonCT (MaHD, UserID, MaDV, TenDV, SoLuong, DonViTinh, DonGia, TrangThai, TongTien, MoTa) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                entity.getMaHD(),
                entity.getUserID(),
                entity.getMaDV(),
                entity.getTenDV(),
                entity.getSoLuong(),
                entity.getDonViTinh(),
                entity.getDonGia(),
                entity.getTrangThai(),
                entity.getTongTien(),
                entity.getMoTa());
    }

    @Override
    public void update(HoaDonCT entity) {
        String sql = "UPDATE HoaDonCT SET MaHD=?, UserID=?, MaDV=?, TenDV=?, SoLuong=?, DonViTinh=?, DonGia=?, TrangThai=?, TongTien=?, MoTa=? WHERE MaCTHD=?";
        XJdbc.update(sql,
                entity.getMaHD(),
                entity.getUserID(),
                entity.getMaDV(),
                entity.getTenDV(),
                entity.getSoLuong(),
                entity.getDonViTinh(),
                entity.getDonGia(),
                entity.getTrangThai(),
                entity.getTongTien(),
                entity.getMoTa(),
                entity.getMaCTHD());
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM HoaDonCT WHERE MaCTHD=?";
        XJdbc.update(sql, id);
    }

    public void deleteByMaHD(String maHD) {
        String sql = "DELETE FROM HoaDonCT WHERE MaHD=?";
        XJdbc.update(sql, maHD);
    }

    public void deleteByMaDV(String maDV) {
        String sql = "DELETE FROM HoaDonCT WHERE MaDV=?";
        XJdbc.update(sql, maDV);
    }

    @Override
    public HoaDonCT selectById(Integer id) {
        String sql = "SELECT * FROM HoaDonCT WHERE MaCTHD=?";
        List<HoaDonCT> list = selectBySql(sql, id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<HoaDonCT> selectAll() {
        String sql = "SELECT * FROM HoaDonCT";
        return selectBySql(sql);
    }

    public List<HoaDonCT> selectByMaHD(String maHD) {
        String sql = "SELECT * FROM HoaDonCT WHERE MaHD=?";
        return selectBySql(sql, maHD);
    }

    @Override
    protected List<HoaDonCT> selectBySql(String sql, Object... args) {
        List<HoaDonCT> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.query(sql, args)) {
            while (rs.next()) {
                HoaDonCT entity = new HoaDonCT();
                entity.setMaCTHD(rs.getInt("MaCTHD"));
                entity.setMaHD(rs.getString("MaHD"));
                entity.setUserID(rs.getString("UserID"));
                entity.setMaDV(rs.getString("MaDV"));
                entity.setTenDV(rs.getString("TenDV"));
                entity.setSoLuong(rs.getInt("SoLuong"));
                entity.setDonViTinh(rs.getString("DonViTinh"));
                entity.setDonGia(rs.getDouble("DonGia"));
                entity.setTrangThai(rs.getString("TrangThai"));
                entity.setTongTien(rs.getDouble("TongTien"));
                entity.setMoTa(rs.getString("MoTa"));
                list.add(entity);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<Object[]> getDichVuByMaHD(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT 
                MaDV, TenDV, MoTa, DonViTinh, DonGia, SoLuong,(SoLuong * DonGia) AS ThanhTien, TrangThai
            FROM HoaDonCT 
            WHERE MaHD = ?
            ORDER BY MaDV ASC;
        """;

        try (PreparedStatement stmt = XJdbc.getStmt(sql, maHD); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("MaDV"),
                    rs.getString("TenDV"),
                    rs.getString("MoTa"),
                    rs.getString("DonViTinh"),
                    rs.getDouble("DonGia"),
                    rs.getInt("SoLuong"),
                    rs.getDouble("ThanhTien"),
                    rs.getString("TrangThai")
                };
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public HoaDonCT selectByMaHDAndMaDV(String maHD, String maDV) {
        String sql = "SELECT * FROM HoaDonCT WHERE MaHD=? AND MaDV=?";
        List<HoaDonCT> list = selectBySql(sql, maHD, maDV);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insertDefaultServices(String maHD, String userID, String maPT) {
        // Danh sách các dịch vụ mặc định
        Object[][] defaultServices = {
            {"Điện", "Kwh", 0, 0.0, "NULL", "NULL"},
            {"Nước", "Khối", 0, 0.0, "NULL", "NULL"},
            {"Internet", "Router", 0, 0.0, "NULL", "NULL"},
            {"Rác", "Phòng", 0, 0.0, "NULL", "NULL"},
            {"Sửa chữa", "", 0, 0.0, "NULL", "NULL"}
        };

        for (int i = 0; i < defaultServices.length; i++) {
            String maDV = "DV" + maPT + "-" + (i + 1);
            String tenDV = (String) defaultServices[i][0];
            String donViTinh = (String) defaultServices[i][1];
            int soLuong = (int) defaultServices[i][2];
            double donGia = (double) defaultServices[i][3];
            String trangThai = (String) defaultServices[i][4];
            String moTa = (String) defaultServices[i][5];
            double tongTien = soLuong * donGia;

            HoaDonCT hoaDonCT = new HoaDonCT(
                    0, maHD, userID, maDV, tenDV,
                    soLuong, donViTinh, donGia,
                    trangThai, tongTien, moTa
            );

            this.insert(hoaDonCT);
        }
    }

    public boolean kiemTraMaDV(String maDV) {
        String sql = "SELECT COUNT(*) FROM HoaDonCT WHERE MaDV = ?";
        try {
            ResultSet rs = XJdbc.query(sql, maDV);
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void updateByMaDV(HoaDonCT entity) {
        String sql = "UPDATE HoaDonCT SET TenDV=?, SoLuong=?, DonViTinh=?, DonGia=?, TrangThai=?, TongTien=?, MoTa=? WHERE MaDV=?";
        XJdbc.update(sql,
                entity.getTenDV(),
                entity.getSoLuong(),
                entity.getDonViTinh(),
                entity.getDonGia(),
                entity.getTrangThai(),
                entity.getTongTien(),
                entity.getMoTa(),
                entity.getMaDV());
    }
}
