package com.edusys.dao;

import com.edusys.utils.XJdbc;
import com.edusys.entity.HoaDon;
import java.math.BigDecimal;
import java.sql.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import javax.swing.JOptionPane;
import java.util.Date;

/**
 * DAO quản lý bảng HoaDon
 */
public class HoaDonDao extends EduSysDAO<HoaDon, String> {
    public static String getCugetCustomerIDfromUserID(String userID) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    public void insert(HoaDon model) {
        String sql = "INSERT INTO HoaDon (MaHD, CustomerID, TrangThai, NgayThanhToan, HinhThuc, TongTien) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getMaHD(),
                model.getCustomerID(),
                model.getTrangThai(),
                model.getNgayThanhToan(),
                model.getHinhThuc(),
                model.getTongTien());
    }

    public void update(HoaDon model) {
        String sql = "UPDATE HoaDon SET CustomerID=?, TrangThai=?, NgayThanhToan=?, HinhThuc=?, TongTien=? WHERE MaHD=?";
        XJdbc.update(sql,
                model.getCustomerID(),
                model.getTrangThai(),
                model.getNgayThanhToan(),
                model.getHinhThuc(),
                model.getTongTien(),
                model.getMaHD());
    }

    public void delete(String maHD) {
        String sql = "DELETE FROM HoaDon WHERE MaHD=?";
        XJdbc.update(sql, maHD);
    }

    public List<HoaDon> selectAll() {
        String sql = "SELECT * FROM HoaDon";
        return selectBySql(sql);
    }

    public HoaDon selectById(String maHD) {
        String sql = "SELECT * FROM HoaDon WHERE MaHD=?";
        List<HoaDon> list = selectBySql(sql, maHD);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<HoaDon> selectByCustomerId(String customerId) {
        String sql = "SELECT * FROM HoaDon WHERE CustomerID = ?";
        return selectBySql(sql, customerId);
    }

    protected List<HoaDon> selectBySql(String sql, Object... args) {
        List<HoaDon> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                HoaDon entity = new HoaDon();
                entity.setMaHD(rs.getString("MaHD"));
                entity.setCustomerID(rs.getString("CustomerID"));
                entity.setTrangThai(rs.getString("TrangThai"));
                entity.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                entity.setHinhThuc(rs.getString("HinhThuc"));
                entity.setTongTien(rs.getDouble("TongTien"));
                list.add(entity);
            }
            rs.getStatement().getConnection().close();
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi truy vấn dữ liệu Hóa Đơn!", ex);
        }
        return list;
    }

    public List<Object[]> getHoaDonChiTiet(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = """
        SELECT ct.MaCTHD, ct.MaHD, dv.TenDV, ct.SoLuong, ct.DonGia, ct.TongTien
        FROM HoaDonCT ct
        JOIN DichVu dv ON ct.MaDV = dv.MaDV
        WHERE ct.MaHD = ?
        """;

        try (ResultSet rs = XJdbc.query(sql, maHD)) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("MaCTHD"),
                    rs.getString("MaHD"),
                    rs.getString("TenDV"),
                    rs.getInt("SoLuong"),
                    rs.getDouble("DonGia"),
                    rs.getDouble("TongTien")
                };
                list.add(row);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn chi tiết hóa đơn!", e);
        }
        return list;
    }

    public List<Object[]> getCongNoData(String soPhong, String trangThai, String month, String year) {
        List<Object[]> list = new ArrayList<>();
        String sql = "{CALL sp_GetCongNoData(?, ?, ?, ?)}"; // Gọi procedure

        try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
            stmt.setString(1, soPhong);

            // Xử lý tham số NULL khi chọn "Tất cả"
            if (trangThai.equals("Tất cả")) {
                stmt.setNull(2, Types.VARCHAR);
            } else {
                stmt.setString(2, trangThai);
            }

            if (month.equals("Tất cả")) {
                stmt.setNull(3, Types.INTEGER);
            } else {
                stmt.setInt(3, Integer.parseInt(month));
            }

            if (year.equals("Tất cả")) {
                stmt.setNull(4, Types.INTEGER);
            } else {
                stmt.setInt(4, Integer.parseInt(year));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                        rs.getString("SoPhong"),
                        rs.getString("MaHD"),
                        rs.getString("NgayThanhToan"), // Đã format từ SQL
                        rs.getString("TrangThai")
                    };
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi truy vấn dữ liệu Công Nợ!", e);
        }
        return list;
    }

    public List<Object[]> getCongNoCTData(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = "{CALL sp_GetCongNoDataCT(?)}";

        try (PreparedStatement stmt = XJdbc.getStmt(sql, maHD); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Thêm dữ liệu vào danh sách
                Object[] row = {
                    rs.getString("SoPhong"),
                    rs.getDouble("TienPhong"),
                    rs.getString("UserID"),
                    rs.getString("MaHD"),
                    rs.getString("HinhThuc"),
                    rs.getDate("Ngay"),
                    rs.getString("TrangThai"),};
                list.add(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi truy vấn dữ liệu Công Nợ CT: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getDistinctNgayThanhToan() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT NgayThanhToan FROM HoaDon ORDER BY NgayThanhToan DESC";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // Định dạng ngày chuẩn

        try (ResultSet rs = XJdbc.query(sql)) {
            while (rs.next()) {
                list.add(sdf.format(rs.getDate("NgayThanhToan"))); // Chuyển thành String
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<HoaDon> selectByDate(String selectedDate) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon WHERE CONVERT(VARCHAR, NgayThanhToan, 23) = ? ORDER BY NgayThanhToan DESC";

        try (ResultSet rs = XJdbc.query(sql, selectedDate)) {
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getString("MaHD"));
                hd.setCustomerID(rs.getString("CustomerID"));
                hd.setTrangThai(rs.getString("TrangThai"));
                hd.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                hd.setHinhThuc(rs.getString("HinhThuc"));
                hd.setTongTien(rs.getDouble("TongTien"));
                list.add(hd);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HoaDon> selectByMonthAndStatus(int month, String status) {
        List<HoaDon> list = new ArrayList<>();
        String sql = """
            SELECT * FROM HoaDon
            WHERE MONTH(NgayThanhToan) = ? AND TrangThai = ?
            ORDER BY NgayThanhToan DESC
        """;

        try (ResultSet rs = XJdbc.query(sql, month, status)) {
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getString("MaHD"));
                hd.setCustomerID(rs.getString("CustomerID"));
                hd.setTrangThai(rs.getString("TrangThai"));
                hd.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                hd.setHinhThuc(rs.getString("HinhThuc"));
                hd.setTongTien(rs.getDouble("TongTien"));
                list.add(hd);
            }
            rs.getStatement().getConnection().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HoaDon> selectByStatus(String status) {
        List<HoaDon> list = new ArrayList<>();
        String sql = """
        SELECT * FROM HoaDon
        WHERE TrangThai = ?
        ORDER BY NgayThanhToan DESC
    """;

        try (ResultSet rs = XJdbc.query(sql, status)) {
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getString("MaHD"));
                hd.setCustomerID(rs.getString("CustomerID"));
                hd.setTrangThai(rs.getString("TrangThai"));
                hd.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                hd.setHinhThuc(rs.getString("HinhThuc"));
                hd.setTongTien(rs.getDouble("TongTien"));
                list.add(hd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HoaDon> selectByMonth(int month) {
        List<HoaDon> list = new ArrayList<>();
        String sql = """
        SELECT * FROM HoaDon
        WHERE MONTH(NgayThanhToan) = ?
        ORDER BY NgayThanhToan ASC
    """;

        try (ResultSet rs = XJdbc.query(sql, month)) {
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHD(rs.getString("MaHD"));
                hd.setCustomerID(rs.getString("CustomerID"));
                hd.setTrangThai(rs.getString("TrangThai"));
                hd.setNgayThanhToan(rs.getDate("NgayThanhToan"));
                hd.setHinhThuc(rs.getString("HinhThuc"));
                hd.setTongTien(rs.getDouble("TongTien"));
                list.add(hd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteHoaDon(String maHD) {
        try {
            String sqlDeleteCT = "DELETE FROM HoaDonCT WHERE MaHD = ?";
            String sqlDeleteHD = "DELETE FROM HoaDon WHERE MaHD = ?";

            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc muốn xóa hóa đơn này?\nHóa đơn chi tiết liên quan cũng sẽ bị xóa!", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                XJdbc.update(sqlDeleteCT, maHD); // Xóa hóa đơn chi tiết trước
                XJdbc.update(sqlDeleteHD, maHD); // Sau đó xóa hóa đơn
                JOptionPane.showMessageDialog(null, "Xóa hóa đơn và hóa đơn chi tiết thành công!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa hóa đơn: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean kiemTraCustomerID(String customerID) {
        String sql = "SELECT COUNT(*) FROM Customer WHERE CustomerID = ?";
        try {
            ResultSet rs = XJdbc.query(sql, customerID);
            if (rs.next()) {
                return rs.getInt(1) > 0; // Nếu có ít nhất 1 dòng, CustomerID tồn tại
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean kiemTraMaHD(String maHD) {
        String sql = "SELECT COUNT(*) FROM HoaDon WHERE MaHD = ?";
        try {
            ResultSet rs = XJdbc.query(sql, maHD);
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getCustomerIDfromUserID(String userID) {
        String sql = "SELECT CustomerID FROM Customer WHERE UserID = ?";
        try {
            ResultSet rs = XJdbc.query(sql, userID);
            if (rs.next()) {
                return rs.getString("CustomerID"); // Trả về CustomerID nếu tìm thấy
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi truy vấn CustomerID từ UserID!", e);
        }
        return null; // Trả về null nếu không tìm thấy
    }
    public String FullNamegetfromCustomerID(String customerID) {
        String sql = "SELECT Fullname FROM Customer WHERE CustomerID = ?";
        try {
            ResultSet rs = XJdbc.query(sql, customerID);
            if (rs.next()) {
                return rs.getString("FullName"); // Trả về CustomerID nếu tìm thấy
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi truy vấn FullName từ CustomerID!", e);
        }
        return null; // Trả về null nếu không tìm thấy
    }
    
public double getTotalRevenue() {
    String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE TrangThai = N'Đã đóng'";
    try (ResultSet rs = XJdbc.query(sql)) {
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

public double getRevenueByMonth(int month, int year) {
    String sql = "SELECT SUM(TongTien) FROM HoaDon " +
            "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
            "AND TrangThai = N'Đã đóng'";
    try (ResultSet rs = XJdbc.query(sql, month, year)) {
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

public double getRevenueByQuarter(int quarter, int year) {
    String sql = "SELECT SUM(TongTien) FROM HoaDon " +
            "WHERE DATEPART(QUARTER, NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
            "AND TrangThai = N'Đã đóng'";
    try (ResultSet rs = XJdbc.query(sql, quarter, year)) {
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

public double getRevenueByYear(int year) {
    String sql = "SELECT SUM(TongTien) FROM HoaDon " +
            "WHERE YEAR(NgayThanhToan) = ? AND TrangThai = N'Đã đóng'";
    try (ResultSet rs = XJdbc.query(sql, year)) {
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}
   
public List<Object[]> getCongNoByMonth(String soPhong, int month) {
    List<Object[]> list = new ArrayList<>();
    String sql = """
        SELECT ds.ID_Phong AS SoPhong, hd.MaHD, hd.NgayThanhToan, hd.TrangThai
        FROM HoaDon hd
        JOIN Customer c ON hd.CustomerID = c.CustomerID
        JOIN PhongTro pt ON c.MaPT = pt.MaPT
        JOIN DS_PhongTro ds ON pt.ID_Phong = ds.ID_Phong
        WHERE ds.ID_Phong LIKE ? AND MONTH(hd.NgayThanhToan) = ?
        ORDER BY hd.NgayThanhToan DESC;
    """;

    try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
        stmt.setString(1, "%" + soPhong + "%");
        stmt.setInt(2, month);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("SoPhong"),
                    rs.getString("MaHD"),
                    rs.getDate("NgayThanhToan"),
                    rs.getString("TrangThai")
                };
                list.add(row);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Lỗi truy vấn dữ liệu Công Nợ theo tháng!", e);
    }
    return list;
}

public List<Object[]> getCongNoByStatus(String soPhong, String status) {
    List<Object[]> list = new ArrayList<>();
    String sql = """
        SELECT ds.ID_Phong AS SoPhong, hd.MaHD, hd.NgayThanhToan, hd.TrangThai
        FROM HoaDon hd
        JOIN Customer c ON hd.CustomerID = c.CustomerID
        JOIN PhongTro pt ON c.MaPT = pt.MaPT
        JOIN DS_PhongTro ds ON pt.ID_Phong = ds.ID_Phong
        WHERE ds.ID_Phong LIKE ? AND hd.TrangThai = ?
        ORDER BY hd.NgayThanhToan DESC;
    """;

    try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
        stmt.setString(1, "%" + soPhong + "%");
        stmt.setString(2, status);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("SoPhong"),
                    rs.getString("MaHD"),
                    rs.getDate("NgayThanhToan"),
                    rs.getString("TrangThai")
                };
                list.add(row);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Lỗi truy vấn dữ liệu Công Nợ theo trạng thái!", e);
    }
    return list;
}

public List<Object[]> getCongNoByMonthAndStatus(String soPhong, int month, String status) {
    List<Object[]> list = new ArrayList<>();
    String sql = """
        SELECT ds.ID_Phong AS SoPhong, hd.MaHD, hd.NgayThanhToan, hd.TrangThai
        FROM HoaDon hd
        JOIN Customer c ON hd.CustomerID = c.CustomerID
        JOIN PhongTro pt ON c.MaPT = pt.MaPT
        JOIN DS_PhongTro ds ON pt.ID_Phong = ds.ID_Phong
        WHERE ds.ID_Phong LIKE ? AND MONTH(hd.NgayThanhToan) = ? AND hd.TrangThai = ?
        ORDER BY hd.NgayThanhToan DESC;
    """;

    try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
        stmt.setString(1, "%" + soPhong + "%");
        stmt.setInt(2, month);
        stmt.setString(3, status);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("SoPhong"),
                    rs.getString("MaHD"),
                    rs.getDate("NgayThanhToan"),
                    rs.getString("TrangThai")
                };
                list.add(row);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Lỗi truy vấn dữ liệu Công Nợ theo tháng và trạng thái!", e);
    }
    return list;
}
   
    public String getMaPTFromCustomerID(String customerID) {
        String sql = "SELECT MaPT FROM Customer WHERE CustomerID = ?";
        try {
            ResultSet rs = XJdbc.query(sql, customerID);
            if (rs.next()) {
                return rs.getString("MaPT");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public String generateNextMaHD() {
    String sql = "SELECT MAX(MaHD) FROM HoaDon";
    try {
        ResultSet rs = XJdbc.query(sql);
        if (rs.next()) {
            String maxMaHD = rs.getString(1);
            if (maxMaHD == null) {
                return "HD001"; // Nếu chưa có hóa đơn nào
            }
            
            // Lấy số từ mã hóa đơn lớn nhất
            int num = Integer.parseInt(maxMaHD.substring(2)) + 1;
            return "HD" + String.format("%03d", num);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return "HD001"; // Mặc định nếu có lỗi
}

    public Date getNextPaymentDate(String maPT) {
        String sql = """
            SELECT MAX(hd.NgayThanhToan) 
            FROM HoaDon hd
            JOIN Customer c ON hd.CustomerID = c.CustomerID
            WHERE c.MaPT = ?
        """;

        try {
            ResultSet rs = XJdbc.query(sql, maPT);
            if (rs.next()) {
                Date lastDate = rs.getDate(1);
                if (lastDate == null) {
                    return new java.util.Date(); // Ngày hiện tại nếu chưa có hóa đơn nào
                }

                // Tăng tháng lên 1
                Calendar cal = Calendar.getInstance();
                cal.setTime(lastDate);
                cal.add(Calendar.MONTH, 1);
                return cal.getTime();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new java.util.Date(); // Mặc định nếu có lỗi
    }
    
    public String getEmailByUserID(String userID){
        String sql = "SELECT Email FROM Users WHERE UserID = ?";
        try {
            ResultSet rs = XJdbc.query(sql, userID);
            if (rs.next()) {
                return rs.getString("Email");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
public void deleteByCustomerID(String customerID) {
    String sql = "DELETE FROM HoaDon WHERE CustomerID = ?";
    XJdbc.update(sql, customerID);
}

public void deleteHoaDonCTByCustomerID(String customerID) {
    String sql = "DELETE FROM HoaDonCT WHERE MaHD IN (SELECT MaHD FROM HoaDon WHERE CustomerID = ?)";
    XJdbc.update(sql, customerID);
}
public List<Integer> getDistinctYears() {
    List<Integer> years = new ArrayList<>();
    String sql = "SELECT DISTINCT YEAR(NgayThanhToan) AS Year FROM HoaDon ORDER BY Year DESC";
    
    try (ResultSet rs = XJdbc.query(sql)) {
        while (rs.next()) {
            years.add(rs.getInt("Year"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return years;
}

public List<Object[]> getCongNoData(String soPhong, String trangThai, String month, String year, String tinhTrangHoaDon) {
    List<Object[]> list = new ArrayList<>();
    String sql = "{CALL sp_GetCongNoData(?, ?, ?, ?, ?)}"; // Updated to include new parameter

    try (PreparedStatement stmt = XJdbc.getStmt(sql)) {
        stmt.setString(1, soPhong);

        // Xử lý tham số NULL khi chọn "Tất cả"
        if (trangThai.equals("Tất cả")) {
            stmt.setNull(2, Types.VARCHAR);
        } else {
            stmt.setString(2, trangThai);
        }

        if (month.equals("Tất cả")) {
            stmt.setNull(3, Types.INTEGER);
        } else {
            stmt.setInt(3, Integer.parseInt(month));
        }

        if (year.equals("Tất cả")) {
            stmt.setNull(4, Types.INTEGER);
        } else {
            stmt.setInt(4, Integer.parseInt(year));
        }

        // Xử lý tình trạng hóa đơn
        if (tinhTrangHoaDon == null || tinhTrangHoaDon.equals("Tất cả")) {
            stmt.setNull(5, Types.VARCHAR);
        } else {
            stmt.setString(5, tinhTrangHoaDon);
        }

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getString("SoPhong"),
                    rs.getString("MaHD"),
                    rs.getString("NgayThanhToan"), // Đã format từ SQL
                    rs.getString("TrangThai")
                };
                list.add(row);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Lỗi truy vấn dữ liệu Công Nợ!", e);
    }
    return list;
}
}
    