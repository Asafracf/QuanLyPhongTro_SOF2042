package com.edusys.dao;

import com.edusys.utils.XJdbc;
import com.edusys.entity.Customer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


/**
 * DAO quản lý bảng Customer
 */
import java.sql.*;

public class CustomerDao {
public String getCustomerIDByUserID(String userID) {
    String sql = "SELECT CustomerID FROM Customer WHERE UserID = ?";
    try (ResultSet rs = XJdbc.query(sql, userID)) {
        if (rs.next()) {
            return rs.getString("CustomerID");
        }
    } catch (SQLException ex) {
        System.err.println("Lỗi truy vấn CustomerID: " + ex.getMessage());
    }
    return null;
}

    public void insert(Customer model) {
        String sql = "INSERT INTO Customer (CustomerID, UserID, MaPT, FullName, Phone, CMND_CCCD) VALUES (?, ?, ?, ?, ?, ?)";
        XJdbc.update(sql,
                model.getCustomerID(),
                model.getUserID(),
                model.getMaPT(),
                model.getFullName(),
                model.getPhone(),
                model.getCmnd());
    }

    public void update(Customer model) {
        String sql = "UPDATE Customer SET UserID=?, MaPT=?, FullName=?, Phone=?, CMND_CCCD=? WHERE CustomerID=?";
        XJdbc.update(sql,
                model.getUserID(),
                model.getMaPT(),
                model.getFullName(),
                model.getPhone(),
                model.getCmnd(),
                model.getCustomerID());
    }

    public void delete(String customerID) {
        String sql = "DELETE FROM Customer WHERE CustomerID=?";
        XJdbc.update(sql, customerID);
    }
    public void deleteHoaDon(String customerID) {
        String sql = "DELETE FROM HoaDon WHERE CustomerID=?";
        XJdbc.update(sql, customerID);
    }
    

    public List<Customer> selectAll() {
        String sql = "SELECT * FROM Customer";
        return selectBySql(sql);
    }

    public Customer selectById(String customerID) {
        String sql = "SELECT * FROM Customer WHERE CustomerID=?";
        List<Customer> list = selectBySql(sql, customerID);
        return list.isEmpty() ? null : list.get(0);
    }
public Customer getCustomerByUserID(String userID) {
    String sql = "SELECT * FROM Customer WHERE UserID = ?";
    try {
        ResultSet rs = XJdbc.query(sql, userID);
        if (rs.next()) {
            Customer c = new Customer();
            c.setCustomerID(rs.getString("CustomerID"));
            c.setUserID(rs.getString("UserID"));
            c.setMaPT(rs.getString("MaPT"));
            c.setFullName(rs.getString("FullName"));
            c.setPhone(rs.getString("Phone"));
            c.setCmnd(rs.getString("CMND_CCCD"));
            return c;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}
    public List<Customer> selectByKeyword(String keyword) {
        String sql = "SELECT * FROM Customer WHERE FullName LIKE ? OR Phone LIKE ?";
        return selectBySql(sql, "%" + keyword + "%", "%" + keyword + "%");
    }

    protected List<Customer> selectBySql(String sql, Object... args) {
        List<Customer> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                Customer entity = new Customer();
                entity.setCustomerID(rs.getString("CustomerID"));
                entity.setUserID(rs.getString("UserID"));
                entity.setMaPT(rs.getString("MaPT"));
                entity.setFullName(rs.getString("FullName"));
                entity.setPhone(rs.getString("Phone"));
                entity.setCmnd(rs.getString("CMND_CCCD"));

                list.add(entity);
            }
            rs.getStatement().getConnection().close();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }
    public List<Customer> selectByMaPT(String maPT) {
    String sql = "SELECT * FROM Customer WHERE MaPT = ?";
    return selectBySql(sql, maPT);
}
}
