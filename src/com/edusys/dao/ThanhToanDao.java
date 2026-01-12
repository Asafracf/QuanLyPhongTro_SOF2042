package com.edusys.dao;

import com.edusys.entity.ThanhToan;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.sql.SQLException;
import java.util.List;




/**
 * DAO quản lý bảng ThanhToan
 */
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý bảng ThanhToan
 */
public class ThanhToanDao extends EduSysDAO<ThanhToan, String> {

    public void insert(ThanhToan model) {
        String sql = "INSERT INTO ThanhToan (MaTT, MaKH, NgayThanhToan, TongTien, HinhThuc, GhiChu) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getMaTT(),
                model.getMaKH(),
                new java.sql.Date(model.getNgayThanhToan().getTime()),
                model.getTongTien(),
                model.getHinhThuc(),
                model.getGhiChu());
    }

    public void update(ThanhToan model) {
        String sql = "UPDATE ThanhToan SET MaKH=?, NgayThanhToan=?, TongTien=?, HinhThuc=?, GhiChu=? WHERE MaTT=?";
        XJdbc.update(sql,
                model.getMaKH(),
                new java.sql.Date(model.getNgayThanhToan().getTime()),
                model.getTongTien(),
                model.getHinhThuc(),
                model.getGhiChu(),
                model.getMaTT());
    }

    public void delete(String maTT) {
        String sql = "DELETE FROM ThanhToan WHERE MaTT=?";
        XJdbc.update(sql, maTT);
    }

    public List<ThanhToan> selectAll() {
        String sql = "SELECT * FROM ThanhToan";
        return selectBySql(sql);
    }

    public ThanhToan selectById(String maTT) {
        String sql = "SELECT * FROM ThanhToan WHERE MaTT=?";
        List<ThanhToan> list = selectBySql(sql, maTT);
        return list.size() > 0 ? list.get(0) : null;
    }

    public List<ThanhToan> selectByKeyword(String keyword) {
        String sql = "SELECT * FROM ThanhToan WHERE MaKH LIKE ? OR HinhThuc LIKE ?";
        return this.selectBySql(sql, "%" + keyword + "%", "%" + keyword + "%");
    }
    

    protected List<ThanhToan> selectBySql(String sql, Object... args) {
        List<ThanhToan> list = new ArrayList<>();
        try {
            ResultSet rs = null;
            try {
                rs = XJdbc.query(sql, args);
                while (rs.next()) {
                    ThanhToan entity = new ThanhToan();
                    entity.setMaTT(rs.getString("MaTT"));
                    entity.setMaKH(rs.getString("MaKH"));
                    entity.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                    entity.setTongTien(rs.getDouble("TongTien"));
                    entity.setHinhThuc(rs.getString("HinhThuc"));
                    entity.setGhiChu(rs.getString("GhiChu"));

                    list.add(entity);
                }
            } finally {
                rs.getStatement().getConnection().close();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }
}
