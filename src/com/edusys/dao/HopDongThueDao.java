package com.edusys.dao;

import com.edusys.utils.XJdbc;
import com.edusys.entity.HopDongThue;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.*;

/**
 * DAO quản lý bảng HopDongThue
 */
public class HopDongThueDao extends EduSysDAO<HopDongThue, String> {
    private static final Logger LOGGER = Logger.getLogger(HopDongThueDao.class.getName());

    public void insert(HopDongThue model) {
        String sql = "INSERT INTO HopDongThue (MaHDT, UserID, CustomerID, NgayTao, TienCoc, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getMaHDT(),
                model.getUserID(),
                model.getCustomerID(),
                new java.sql.Date(model.getNgayTao().getTime()),
                model.getTienCoc(),
                model.getTrangThai());
    }

    public void update(HopDongThue model) {
        String sql = "UPDATE HopDongThue SET UserID=?, CustomerID=?, NgayTao=?, TienCoc=?, TrangThai=? WHERE MaHDT=?";
        XJdbc.update(sql,
                model.getUserID(),
                model.getCustomerID(),
                new java.sql.Date(model.getNgayTao().getTime()),
                model.getTienCoc(),
                model.getTrangThai(),
                model.getMaHDT());
    }

    public void delete(String maHDT) {
        String sql = "DELETE FROM HopDongThue WHERE MaHDT=?";
        XJdbc.update(sql, maHDT);
    }

    public List<HopDongThue> selectAll() {
        String sql = "SELECT * FROM HopDongThue";
        return selectBySql(sql);
    }

    public HopDongThue selectById(String maHDT) {
        String sql = "SELECT * FROM HopDongThue WHERE MaHDT=?";
        List<HopDongThue> list = selectBySql(sql, maHDT);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<HopDongThue> selectByKeyword(String keyword) {
        String sql = "SELECT * FROM HopDongThue WHERE UserID LIKE ? OR CustomerID LIKE ? OR TrangThai LIKE ?";
        return this.selectBySql(sql, "%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%");
    }

    @Override
    public List<HopDongThue> selectBySql(String sql, Object... args) {
    List<HopDongThue> list = new ArrayList<>();
    try (ResultSet rs = XJdbc.query(sql, args)) {
        if (rs == null) {
            LOGGER.warning("Query trả về null: " + sql);
            return list; // Trả về danh sách rỗng nếu không có dữ liệu
        }

        while (rs.next()) {
            HopDongThue entity = new HopDongThue();
            entity.setMaHDT(rs.getString("MaHDT"));
            entity.setUserID(rs.getString("UserID"));
            entity.setCustomerID(rs.getString("CustomerID"));
            entity.setNgayTao(rs.getDate("NgayTao"));
            entity.setTienCoc(rs.getDouble("TienCoc"));
            entity.setTrangThai(rs.getString("TrangThai"));

            list.add(entity);
        }
    } catch (SQLException ex) {
        LOGGER.log(Level.SEVERE, "Lỗi khi truy vấn hợp đồng thuê. SQL: " + sql, ex);
        throw new RuntimeException(ex);
    }
    return list;
    }
    public String getNextMaHDT() {
    String sql = "SELECT MaHDT FROM HopDongThue WHERE MaHDT LIKE 'HDT%' ORDER BY MaHDT";
    List<String> existingCodes = new ArrayList<>();
    
    try (ResultSet rs = XJdbc.query(sql)) {
        while (rs.next()) {
            existingCodes.add(rs.getString(1));
        }
        
        if (existingCodes.isEmpty()) {
            return "HDT001";
        }
        
        // Tìm số tiếp theo trong dãy
        for (int i = 0; i < existingCodes.size(); i++) {
            String expectedCode = String.format("HDT%03d", i + 1);
            if (!existingCodes.get(i).equals(expectedCode)) {
                return expectedCode;
            }
        }
        
        // Nếu tất cả các mã đều liên tục, trả về mã tiếp theo
        String lastCode = existingCodes.get(existingCodes.size() - 1);
        int nextNumber = Integer.parseInt(lastCode.substring(3)) + 1;
        return String.format("HDT%03d", nextNumber);
    } catch (SQLException ex) {
        Logger.getLogger(HopDongThueDao.class.getName()).log(Level.SEVERE, null, ex);
        return "HDT001"; // Fallback
    }
}
    public void deleteByCustomerID(String customerID) {
    String sql = "DELETE FROM HopDongThue WHERE CustomerID = ?";
    XJdbc.update(sql, customerID);
}
}