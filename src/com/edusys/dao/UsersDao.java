package com.edusys.dao;

import com.edusys.utils.XJdbc;
import com.edusys.entity.Users;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class UsersDao extends EduSysDAO<Users, String> {

    public void insert(Users model) {
        String sql = "INSERT INTO Users (UserID, Password, Role, Email) VALUES (?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getUserID(),
                model.getPassword(),
                model.isRole() ? 1 : 0,  // Chuyển từ boolean sang BIT
                model.getEmail());
    }

    public void update(Users model) {
        String sql = "UPDATE Users SET Password=?, Role=?, Email=? WHERE UserID=?";
        XJdbc.update(sql,
                model.getPassword(),
                model.isRole() ? 1 : 0,
                model.getEmail(),
                model.getUserID());
    }

    public void delete(String userID) {
        String sql = "DELETE FROM Users WHERE UserID=?";
        XJdbc.update(sql, userID);
    }

    public List<Users> selectAll() {
        String sql = "SELECT * FROM Users";
        return selectBySql(sql);
    }

    public Users selectById(String userID) {
        String sql = "SELECT * FROM Users WHERE UserID=?";
        List<Users> list = selectBySql(sql, userID);
        return list.size() > 0 ? list.get(0) : null;
    }

    protected List<Users> selectBySql(String sql, Object... args) {
    List<Users> list = new ArrayList<>();
    try {
        ResultSet rs = null;
        try {
            rs = XJdbc.query(sql, args);
            while (rs.next()) {
                Users entity = new Users();
                entity.setUserID(rs.getString("UserID"));
                entity.setPassword(rs.getString("Password"));
                entity.setRole(rs.getBoolean("Role")); // Lấy giá trị BIT từ SQL
                entity.setEmail(rs.getString("Email"));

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
    // Xóa các bản ghi trong bảng HoaDonCT liên quan đến UserID của Customer
    public void deleteUserByCustomerID(String customerID) {
    // Xóa các bản ghi trong bảng HoaDonCT liên quan đến UserID của Customer
    String sql = "DELETE FROM HoaDonCT WHERE UserID = (SELECT UserID FROM Customer WHERE CustomerID = ?)";
    XJdbc.update(sql, customerID);
    
    // Xóa các bản ghi trong bảng HopDongThue liên quan đến UserID của Customer
    sql = "DELETE FROM HopDongThue WHERE UserID = (SELECT UserID FROM Customer WHERE CustomerID = ?)";
    XJdbc.update(sql, customerID);
    
    // Xóa các bản ghi trong bảng DanhGia liên quan đến CustomerID
    sql = "DELETE FROM DanhGia WHERE CustomerID = ?";
    XJdbc.update(sql, customerID);
    
    // Xóa Customer trước khi xóa User
    sql = "DELETE FROM Customer WHERE CustomerID = ?";
    XJdbc.update(sql, customerID);
    
    // Cuối cùng là xóa User liên quan đến Customer
    sql = "DELETE FROM Users WHERE UserID = (SELECT UserID FROM Customer WHERE CustomerID = ?)";
    XJdbc.update(sql, customerID);
    
    sql = "DELETE FROM Users WHERE UserID = ?";
    XJdbc.update(sql, customerID);
    
}

}
