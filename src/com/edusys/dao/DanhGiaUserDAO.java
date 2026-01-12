/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.edusys.dao;

/**
 *
 * @author Phat Dat
 */
import com.edusys.entity.DanhGiaUser;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class DanhGiaUserDAO {

   public int getNextMaDG() {
    String sql = "SELECT MAX(CAST(MaDG AS INT)) FROM DanhGia";
    try (ResultSet rs = XJdbc.query(sql)) {
        if (rs.next()) {
            int maxMaDG = rs.getInt(1);
            return (maxMaDG > 0) ? maxMaDG + 1 : 1;
        }
    } catch (Exception ex) {
        System.err.println("Lỗi khi lấy MaDG mới: " + ex.getMessage());
    }
    return 1; // Nếu chưa có dữ liệu, bắt đầu từ 1
}

    // Kiểm tra MaDG đã tồn tại chưa
    private boolean checkMaDGExists(int maDG) {
        String sql = "SELECT COUNT(*) FROM DanhGia WHERE MaDG = ?";
        try (ResultSet rs = XJdbc.query(sql, maDG)) {
            if (rs.next()) {
                return rs.getInt(1) > 0; // COUNT > 0 nghĩa là đã tồn tại
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi kiểm tra mã đánh giá: " + e.getMessage(), e);
        }
        return false;
    }

    // Thêm mới đánh giá
    public void insert(DanhGiaUser dg) {
        if (dg.getMaDG() <= 0) {
            throw new IllegalArgumentException("Mã đánh giá không hợp lệ!");
        }
        if (checkMaDGExists(dg.getMaDG())) {
            throw new IllegalArgumentException("Mã đánh giá đã tồn tại, vui lòng thử lại!");
        }

        String sql = "INSERT INTO DanhGia (MaDG, CustomerID, MaPT, SoSao, NhanXet, NgayDanhGia) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql, dg.getMaDG(), dg.getCustomerID(), dg.getMaPT(), dg.getSoSao(), dg.getNhanXet(), dg.getNgayDanhGia());
    }

    // Lấy danh sách tất cả đánh giá
    public List<DanhGiaUser> selectAll() {
        String sql = "SELECT * FROM DanhGia";
        return selectBySql(sql);
    }

    // Truy vấn danh sách theo SQL
    private List<DanhGiaUser> selectBySql(String sql, Object... args) {
        List<DanhGiaUser> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.query(sql, args)) {
            while (rs.next()) {
                DanhGiaUser dg = new DanhGiaUser(
                    rs.getInt("MaDG"),
                    rs.getString("CustomerID"),
                    rs.getString("MaPT"),
                    rs.getInt("SoSao"),
                    rs.getString("NhanXet"),
                    rs.getDate("NgayDanhGia")
                );
                list.add(dg);
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi truy vấn đánh giá: " + e.getMessage(), e);
        }
        return list;
    }
    public List<DanhGiaUser> getDanhGiaByCustomerID(String customerID) {
    String sql = "SELECT * FROM DanhGia WHERE CustomerID = ?";
    return selectBySql(sql, customerID);
}

}

