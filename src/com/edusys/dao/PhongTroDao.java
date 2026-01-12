package com.edusys.dao;

import com.edusys.utils.XJdbc;
import com.edusys.entity.PhongTro;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


/**
 * DAO quản lý bảng PhongTro
 */

public class PhongTroDao extends EduSysDAO<PhongTro, String> {

    @Override
    public void insert(PhongTro model) {
        String sql = "INSERT INTO PhongTro (MaPT, ID_Phong, TrangThaiThue, SoNguoiThue) VALUES (?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getMaPT(),
                model.getIdPhong(),
                model.getTrangThaiThue(),
                model.getSoNguoiThue());
    }

    @Override
    public void update(PhongTro model) {
        String sql = "UPDATE PhongTro SET ID_Phong=?, TrangThaiThue=?,  SoNguoiThue=? WHERE MaPT=?";
        XJdbc.update(sql,
                model.getIdPhong(),
                model.getTrangThaiThue(),
                model.getSoNguoiThue(),
                model.getMaPT());
    }

    @Override
    public void delete(String maPT) {
        String sql = "DELETE FROM PhongTro WHERE MaPT=?";
        XJdbc.update(sql, maPT);
    }

    @Override
    public List<PhongTro> selectAll() {
        String sql = "SELECT * FROM PhongTro";
        return selectBySql(sql);
    }

    @Override
    public PhongTro selectById(String maPT) {
        String sql = "SELECT * FROM PhongTro WHERE MaPT=?";
        List<PhongTro> list = selectBySql(sql, maPT);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<PhongTro> selectByKeyword(String keyword) {
        String sql = "SELECT * FROM PhongTro WHERE MaPT LIKE ?";
        return this.selectBySql(sql, "%" + keyword + "%");
    }
    
    public boolean isIdPhongExists(String idPhong) {
    String sql = "SELECT COUNT(*) FROM PhongTro WHERE ID_Phong = ?";
    try {
        ResultSet rs = XJdbc.query(sql, idPhong);
        try {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } finally {
            rs.getStatement().getConnection().close();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}
    protected List<PhongTro> selectBySql(String sql, Object... args) {
        List<PhongTro> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                PhongTro model = new PhongTro();
                model.setMaPT(rs.getString("MaPT"));
                model.setIdPhong(rs.getString("ID_Phong"));
                model.setTrangThaiThue(rs.getString("TrangThaiThue"));
                model.setSoNguoiThue(rs.getInt("SoNguoiThue"));
                list.add(model);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }
    public String getMaPTByIdPhong(String idPhong) {
        String sql = "SELECT MaPT FROM PhongTro WHERE ID_Phong = ?";
        try (ResultSet rs = XJdbc.query(sql, idPhong)) {
            return rs.next() ? rs.getString("MaPT") : null;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }
    public List<PhongTro> selectByHasIdPhong(boolean hasIdPhong) {
        String sql;
        if (hasIdPhong) {
            sql = "SELECT * FROM PhongTro WHERE ID_Phong IS NOT NULL AND ID_Phong <> ''";
        } else {
            sql = "SELECT * FROM PhongTro WHERE ID_Phong IS NULL OR ID_Phong = ''";
        }
        return selectBySql(sql);
    }
}


