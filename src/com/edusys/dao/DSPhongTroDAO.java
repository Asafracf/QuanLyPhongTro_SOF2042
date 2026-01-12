package com.edusys.dao;

import com.edusys.entity.DSPhongTro;
import com.edusys.utils.XJdbc;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO cho bảng DS_PhongTro
 */
public class DSPhongTroDAO extends EduSysDAO<DSPhongTro, String> {

    public void insert(DSPhongTro model) {
        String sql = "INSERT INTO DS_PhongTro (ID_Phong, DiaChi, MoTa, TrangThai, MaKhu, DienTich, TienPhong) VALUES (?, ?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getIdPhong(),
                model.getDiaChi(),
                model.getMoTa(),
                model.getTrangThai(),
                model.getMaKhu(),
                model.getDienTich(),
                model.getTienPhong());
    }

    public void update(DSPhongTro model) {
        String sql = "UPDATE DS_PhongTro SET DiaChi=?, MoTa=?, TrangThai=?, MaKhu=?, DienTich=?, TienPhong=? WHERE ID_Phong=?";
        XJdbc.update(sql,
                model.getDiaChi(),
                model.getMoTa(),
                model.getTrangThai(),
                model.getMaKhu(),
                model.getDienTich(),
                model.getTienPhong(),
                model.getIdPhong());
    }

    public void delete(String idPhong) {
        String sql = "DELETE FROM DS_PhongTro WHERE ID_Phong=?";
        XJdbc.update(sql, idPhong);
    }

    public List<DSPhongTro> selectAll() {
        String sql = "SELECT * FROM DS_PhongTro";
        return selectBySql(sql);
    }

    public DSPhongTro selectById(String idPhong) {
        String sql = "SELECT * FROM DS_PhongTro WHERE ID_Phong=?";
        List<DSPhongTro> list = selectBySql(sql, idPhong);
        return list.isEmpty() ? null : list.get(0);
    }
    public Object[] getRoomStatistics() {
    String sql = "SELECT " +
            "SUM(CASE WHEN TrangThai = N'Còn trống' THEN 1 ELSE 0 END) AS PhongTrong, " +
            "SUM(CASE WHEN TrangThai = N'Đã thuê' THEN 1 ELSE 0 END) AS PhongDaThue " +
            "FROM DS_PhongTro";
    
    try (ResultSet rs = XJdbc.query(sql)) {
        if (rs.next()) {
            return new Object[]{
                rs.getInt("PhongTrong"),
                rs.getInt("PhongDaThue")
            };
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return new Object[]{0, 0};
}

public int countRoomsByStatus(String status) {
    String sql = "SELECT COUNT(*) FROM DS_PhongTro WHERE TrangThai = ?";
    try (ResultSet rs = XJdbc.query(sql, status)) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}
    public List<DSPhongTro> selectByidphong(String keyword) {
        String sql = "SELECT * FROM DS_PhongTro WHERE ID_Phong LIKE ?";
        return selectBySql(sql, "%" + keyword + "%");
    }
public List<DSPhongTro> selectByKeyword(String keyword) {
    // SQL cơ bản tìm phòng còn trống
    String sql = "SELECT * FROM DS_PhongTro WHERE TrangThai = N'Còn trống' AND ("
            + "DiaChi LIKE ? OR "
            + "MoTa LIKE ? OR "
            + "MaKhu LIKE ? OR "
            + "DienTich LIKE ?";
    
    // Thử parse keyword thành số để tìm kiếm tiền phòng
    try {
        double number = Double.parseDouble(keyword);
        // Nếu là số, thêm điều kiện tìm kiếm theo TienPhong
        sql += " OR TienPhong = ?)";  // Thêm điều kiện số và đóng ngoặc
        return selectBySql(sql, 
            "%" + keyword + "%",  // DiaChi
            "%" + keyword + "%",  // MoTa
            "%" + keyword + "%",  // MaKhu
            "%" + keyword + "%",  // DienTich (dạng chuỗi)
            number               // TienPhong (dạng số)
        );
    } catch (NumberFormatException e) {
        // Nếu không phải số, chỉ đóng ngoặc
        sql += ")";
        return selectBySql(sql, 
            "%" + keyword + "%",  // DiaChi
            "%" + keyword + "%",  // MoTa
            "%" + keyword + "%",  // MaKhu
            "%" + keyword + "%"   // DienTich (dạng chuỗi)
        );
    }
}
public List<DSPhongTro> selectByKeywordAndPrice(String keyword, int maxTienPhong) throws Exception {
    String sql = "SELECT * FROM DS_PhongTro WHERE TrangThai = N'Còn trống' AND TienPhong <= ? AND (" +
                 "DiaChi LIKE ? OR " +
                 "MoTa LIKE ? OR " +
                 "DienTich LIKE ?)";
    
    return this.selectBySql(sql, 
        maxTienPhong,
        "%" + keyword + "%",
        "%" + keyword + "%",
        "%" + keyword + "%"
    );
}

public List<DSPhongTro> selectByKeywordPriceAndArea(String keyword, int maxTienPhong, String maKhu) throws Exception {
    String sql = "SELECT * FROM DS_PhongTro WHERE TrangThai = N'Còn trống' AND TienPhong <= ? AND MaKhu = ? AND (" +
                 "DiaChi LIKE ? OR " +
                 "MoTa LIKE ? OR " +
                 "DienTich LIKE ?)";
    
    return this.selectBySql(sql, 
        maxTienPhong,
        maKhu,
        "%" + keyword + "%",
        "%" + keyword + "%",
        "%" + keyword + "%"
    );
}
public List<DSPhongTro> selectByMaxTienPhong(int maxTienPhong) throws Exception {
    String sql = "SELECT * FROM DS_PhongTro WHERE TienPhong <= ? AND TrangThai = N'Còn trống'";
    // Thêm N trước chuỗi tiếng Việt để tránh lỗi encoding
    return this.selectBySql(sql, maxTienPhong);
}

// Lấy danh sách phòng theo tiền phòng và mã khu
public List<DSPhongTro> selectByTienPhongAndMaKhu(int maxTienPhong, String maKhu) throws Exception {
    String sql = "SELECT * FROM DS_PhongTro WHERE TienPhong <= ? AND MaKhu = ? AND TrangThai = N'Còn trống'";
    return this.selectBySql(sql, maxTienPhong, maKhu);
}

    public List<DSPhongTro> selectAvailableRooms() {
        String sql = "SELECT * FROM DS_PhongTro WHERE TrangThai = N'Còn trống'";
        return selectBySql(sql);
    }


    @Override
    protected List<DSPhongTro> selectBySql(String sql, Object... args) {
        List<DSPhongTro> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                DSPhongTro entity = new DSPhongTro();
                entity.setIdPhong(rs.getString("ID_Phong"));
                entity.setDiaChi(rs.getString("DiaChi"));
                entity.setMoTa(rs.getString("MoTa"));
                entity.setTrangThai(rs.getString("TrangThai"));
                entity.setMaKhu(rs.getString("MaKhu"));
                entity.setDienTich(rs.getString("DienTich"));
                entity.setTienPhong(rs.getDouble("TienPhong"));
                list.add(entity);
            }
            rs.getStatement().getConnection().close();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }
    public List<DSPhongTro> selectByStatus(String trangThai) {
    String sql = "SELECT * FROM DS_PhongTro";
    List<Object> params = new ArrayList<>();
    
    if (trangThai != null && !trangThai.isEmpty()) {
        sql += " WHERE TrangThai = ?";
        params.add(trangThai);
    }
    
    return selectBySql(sql, params.toArray());
}
    public void updateTrangThai(String idPhong, String trangThai) {
    String sql = "UPDATE DS_PhongTro SET TrangThai = ? WHERE ID_Phong = ?";
    XJdbc.update(sql, trangThai, idPhong);
}
}