package com.edusys.dao;

import com.edusys.entity.DichVu;
import com.edusys.utils.XJdbc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý bảng DichVu
 */
public class DichVuDao extends EduSysDAO<DichVu, String> {

    /**
     * Thêm dịch vụ vào bảng DichVu
     */
    @Override
    public void insert(DichVu model) {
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

    /**
     * Cập nhật thông tin dịch vụ
     */
    @Override
    public void update(DichVu model) {
        String sql = "UPDATE DichVu SET TenDV=?, SoLuong=?, DonViTinh=?, DonGia=?, MoTa=?, TrangThai=? WHERE MaDV=?";
        XJdbc.update(sql,
                model.getTenDV(),
                model.getSoLuong(),
                model.getDonViTinh(),
                model.getDonGia(),
                model.getMoTa(),
                model.getTrangThai(),
                model.getMaDV());
    }

    /**
     * Xóa dịch vụ theo MaDV
     */
    @Override
    public void delete(String maDV) {
        String sql = "DELETE FROM DichVu WHERE MaDV=?";
        XJdbc.update(sql, maDV);
    }

    /**
     * Lấy danh sách tất cả dịch vụ
     */
    @Override
    public List<DichVu> selectAll() {
        String sql = "SELECT * FROM DichVu";
        return selectBySql(sql);
    }

    public List<DichVu> selectMaPTvaDV() {
        String sql = """
            SELECT 
                dv.MaDV, 
                pt.MaPT, 
                c.CustomerID,
                dv.TenDV,
                SUM(hct.SoLuong * dv.DonGia) AS TongTien
            FROM DichVu dv
            JOIN HoaDonCT hct ON dv.MaDV = hct.MaDV
            JOIN HoaDon hd ON hct.MaHD = hd.MaHD
            JOIN Customer c ON hd.CustomerID = c.CustomerID
            JOIN PhongTro pt ON c.MaPT = pt.MaPT
            GROUP BY dv.MaDV, pt.MaPT, c.CustomerID, dv.TenDV;
        """;
        return selectBySqlForMaPTvaDV(sql);
    }
public List<DichVu> selectByStatus5(String status) throws Exception {
    String sql = "SELECT * FROM DichVu WHERE TrangThai = ?";
    return this.selectBySql(sql, status);
}
    /**
     * Tìm dịch vụ theo MaDV
     */
    @Override
    public DichVu selectById(String maDV) {
        String sql = "SELECT * FROM DichVu WHERE MaDV=?";
        List<DichVu> list = selectBySql(sql, maDV);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Tìm dịch vụ theo từ khóa (Tên hoặc Mô tả)
     */
    public List<DichVu> selectByMaPTWithDV5(String maPT) {
        String sql = """
        SELECT DV.MaDV, DV.TenDV, DV.SoLuong, DV.DonViTinh, DV.DonGia, DV.MoTa, DV.TrangThai
        FROM DichVu DV
        JOIN HoaDonCT HDCT ON DV.MaDV = HDCT.MaDV
        JOIN HoaDon HD ON HDCT.MaHD = HD.MaHD
        JOIN Customer C ON HD.CustomerID = C.CustomerID
        WHERE C.MaPT = ? AND DV.MaDV LIKE '%-5';
    """;
        return this.selectBySql(sql, maPT);
    }

    public List<DichVu> selectDichVuByMaPT(String maPT) {
        String sql = """
                 
            SELECT 
                dv.MaDV, 
                pt.MaPT, 
                c.CustomerID,
                dv.TenDV,
                SUM(hct.SoLuong * dv.DonGia) AS TongTien
            FROM DichVu dv
            JOIN HoaDonCT hct ON dv.MaDV = hct.MaDV
            JOIN HoaDon hd ON hct.MaHD = hd.MaHD
            JOIN Customer c ON hd.CustomerID = c.CustomerID
            JOIN PhongTro pt ON c.MaPT = pt.MaPT
                 WHERE pt.MaPT = ?
            GROUP BY dv.MaDV, pt.MaPT, c.CustomerID, dv.TenDV;
    """;
        return selectBySqlForMaPTvaDV(sql, maPT);
    }

    /**
     * Truy vấn danh sách dịch vụ theo SQL tùy chỉnh
     */
    @Override
    protected List<DichVu> selectBySql(String sql, Object... args) {
        List<DichVu> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.query(sql, args)) {
            while (rs.next()) {
                DichVu entity = new DichVu();
                entity.setMaDV(rs.getString("MaDV"));
                entity.setTenDV(rs.getString("TenDV"));
                entity.setSoLuong(rs.getInt("SoLuong"));
                entity.setDonViTinh(rs.getString("DonViTinh"));
                entity.setDonGia(rs.getDouble("DonGia"));
                entity.setMoTa(rs.getString("MoTa"));
                entity.setTrangThai(rs.getString("TrangThai"));

                list.add(entity);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi truy vấn DichVu: " + ex.getMessage(), ex);
        }
        return list;
    }

    protected List<DichVu> selectBySqlForMaPTvaDV(String sql, Object... args) {
        List<DichVu> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.query(sql, args)) {
            while (rs.next()) {
                DichVu entity = new DichVu();
                entity.setMaDV(rs.getString("MaDV"));
                entity.setMaPT(rs.getString("MaPT"));
                entity.setCustomerID(rs.getString("CustomerID"));
                entity.setTenDV(rs.getString("TenDV"));
                entity.setTongTien(rs.getDouble("TongTien"));
                list.add(entity);

            }
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi truy vấn DichVuPhongDTO: " + ex.getMessage(), ex);
        }
        return list;
    }

    public List<DichVu> selectByMaDVCTHoTro5() {
        String sql = "SELECT * FROM DichVu WHERE MaDV LIKE '%-5'";
        return selectBySql(sql);
    }

    /**
     * Lấy thông tin dịch vụ theo số phòng
     */
    public List<Object[]> getDichVuBySoPhong(String soPhong) {
        List<Object[]> list = new ArrayList<>();
        String sql = """
        SELECT dv.MaDV, dv.TenDV, dv.MoTa, dv.DonViTinh, dv.DonGia, ct.SoLuong, 
               (ct.SoLuong * dv.DonGia) AS ThanhTien
        FROM HoaDonCT ct
        JOIN DichVu dv ON ct.MaDV = dv.MaDV
        JOIN HoaDon hd ON ct.MaHD = hd.MaHD
        JOIN Customer c ON hd.CustomerID = c.CustomerID
        LEFT JOIN PhongTro pt ON c.MaPT = pt.MaPT
        WHERE pt.ID_Phong = ?;
    """;

        try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
            stmt.setString(1, soPhong);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                        rs.getString("MaDV"), // 0: Mã dịch vụ
                        rs.getString("TenDV"), // 1: Tên dịch vụ
                        rs.getString("MoTa"), // 2: Mô tả
                        rs.getString("DonViTinh"), // 3: Đơn vị tính
                        rs.getDouble("DonGia"), // 4: Đơn giá
                        rs.getInt("SoLuong"), // 5: Số lượng
                        rs.getDouble("ThanhTien") // 6: Thành tiền
                    };
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Số dịch vụ tìm thấy: " + list.size());
        return list;
    }

    public List<Object[]> getDichVuByMaHD(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = """
        SELECT dv.MaDV, dv.TenDV, dv.MoTa, dv.DonViTinh, 
               dv.DonGia, ct.SoLuong, 
               (ct.SoLuong * dv.DonGia) AS ThanhTien, dv.TrangThai
        FROM HoaDonCT ct
        JOIN DichVu dv ON ct.MaDV = dv.MaDV
        WHERE ct.MaHD = ?;
    """;

        try (PreparedStatement stmt = XJdbc.getStmt(sql, maHD); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("MaDV"), // Mã dịch vụ
                    rs.getString("TenDV"), // Tên dịch vụ
                    rs.getString("MoTa"), // Mô tả
                    rs.getString("DonViTinh"), // Đơn vị tính
                    rs.getDouble("DonGia"), // Đơn giá
                    rs.getInt("SoLuong"), // Số lượng
                    rs.getDouble("ThanhTien"), // Thành tiền
                    rs.getString("TrangThai") // Trạng thái 
                };
                list.add(row);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi truy vấn dịch vụ theo Mã Hóa Đơn: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}
