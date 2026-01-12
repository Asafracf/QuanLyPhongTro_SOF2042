/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.dao;
import com.edusys.entity.DSPhongTro;
import com.edusys.entity.DichVu;
import com.edusys.entity.HopDongThue;
import com.edusys.entity.YeuCauHoTro;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author megal
 */
import java.sql.*;
import java.util.*;

public class YeuCauHoTroDao {
    
    public void insert(YeuCauHoTro model) {
        String sql = "INSERT INTO DichVu (MaDV, TenDV, SoLuong, DonViTinh, DonGia, MoTa, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql, 
                model.getMaDV(), 
                model.getTenDV(), 
                model.getSoLuong(), 
                model.getDonViTinh(), 
                model.getDonGia(), 
                model.getMoTa(), 
                model.getTrangThai());
    }
    
    public void update(YeuCauHoTro model) {
        String sql = "UPDATE DichVu  SET TenDV=?, SoLuong=?, DonViTinh=?, DonGia=?, MoTa=?, TrangThai=? WHERE MaDV=?";
        XJdbc.update(sql, 
                model.getTenDV(), 
                model.getSoLuong(), 
                model.getDonViTinh(), 
                model.getDonGia(), 
                model.getMoTa(), 
                model.getTrangThai(), 
                model.getMaDV());
    }
    
    public void delete(String maDV) {
        String sql = "DELETE FROM DichVu  WHERE MaDV=?";
        XJdbc.update(sql, maDV);
    }
    
    public YeuCauHoTro selectById(String maDV) {
        String sql = "SELECT * FROM DichVu  WHERE MaDV=?";
        List<YeuCauHoTro> list = selectBySql(sql, maDV);
        return list.isEmpty() ? null : list.get(0);
    }
    
    public List<YeuCauHoTro> selectAll() {
        String sql = "SELECT * FROM DichVu ";
        return selectBySql(sql);
    }
    
    protected List<YeuCauHoTro> selectBySql(String sql, Object... args) {
        List<YeuCauHoTro> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                YeuCauHoTro entity = new YeuCauHoTro();
                entity.setMaDV(rs.getString("MaDV"));
                entity.setTenDV(rs.getString("TenDV"));
                entity.setSoLuong(rs.getInt("SoLuong"));
                entity.setDonViTinh(rs.getString("DonViTinh"));
                entity.setDonGia(rs.getDouble("DonGia"));
                entity.setMoTa(rs.getString("MoTa"));
                entity.setTrangThai(rs.getString("TrangThai"));
                list.add(entity);
            }
            rs.getStatement().getConnection().close();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }
}