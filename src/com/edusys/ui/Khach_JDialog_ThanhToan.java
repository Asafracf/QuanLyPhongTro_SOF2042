/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.edusys.ui;

import com.edusys.dao.KhachThanhToanDAO;
import com.edusys.entity.HopDongThue;
import com.edusys.entity.KhachThanhToan;
import com.edusys.utils.Auth;
import com.edusys.utils.MsgBox;
import com.edusys.utils.XJdbc;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.Timer;
import javax.swing.table.TableRowSorter;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;

public class Khach_JDialog_ThanhToan extends javax.swing.JFrame {


    // Constructor chính
    public Khach_JDialog_ThanhToan(java.awt.Frame parent, boolean modal) {
    initComponents();
    startDongHo();
    initMonthComboBox();
    loadDataAndUpdateYears(); // Thêm dòng này
    loadCustomerInfo(); 
    cboHT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tiền mặt", "Chuyển khoản" }));
        DefaultComboBoxModel<String> yearModel = new DefaultComboBoxModel<>();
    yearModel.addElement("Tất cả");
    cboNam.setModel(yearModel);
     cboHT.setSelectedIndex(0);
}
   private void initMonthComboBox() {
        String[] months = new String[13];
        months[0] = "Tất cả";
        for (int i = 1; i <= 12; i++) {
            months[i] = "Tháng " + i;
        }
        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(months));
    }
   
    
   private void loadDataAndUpdateYears() {
    DefaultTableModel model = (DefaultTableModel) tblThanhToan.getModel();
    model.setRowCount(0); // Xóa dữ liệu cũ
    
    Set<Integer> years = new TreeSet<>(Collections.reverseOrder());

    try {
        String userID = Auth.user.getUserID();
        
        // 1. TRUY VẤN LẤY NĂM
        String sqlYears = "SELECT DISTINCT YEAR(hd.NgayThanhToan) as nam " +
                         "FROM HoaDon hd " +
                         "JOIN Customer c ON hd.CustomerID = c.CustomerID " +
                         "WHERE c.UserID = ? AND hd.NgayThanhToan IS NOT NULL";
        
        try (ResultSet rsYears = XJdbc.query(sqlYears, userID)) {
            while (rsYears.next()) {
                int year = rsYears.getInt("nam");
                if (year > 0) years.add(year);
            }
        }

        // 2. CẬP NHẬT COMBOBOX NĂM
        SwingUtilities.invokeLater(() -> {
            DefaultComboBoxModel<String> yearModel = new DefaultComboBoxModel<>();
            yearModel.addElement("Tất cả");
            years.forEach(year -> yearModel.addElement(String.valueOf(year)));
            cboNam.setModel(yearModel);
        });

        // 3. TRUY VẤN LẤY DỮ LIỆU CHI TIẾT CHO TABLE
        String sqlData = "SELECT hdct.MaHD, hdct.MaDV, hdct.TenDV, hdct.MoTa, " +
                        "hdct.SoLuong, hdct.DonGia, hdct.TongTien, hd.TrangThai " +
                        "FROM HoaDonCT hdct " +
                        "JOIN HoaDon hd ON hdct.MaHD = hd.MaHD " +
                        "JOIN Customer c ON hd.CustomerID = c.CustomerID " +
                        "WHERE c.UserID = ? " +
                        "ORDER BY hdct.MaHD, hdct.MaDV"; // Sắp xếp theo mã HD và mã DV
        
        try (ResultSet rsData = XJdbc.query(sqlData, userID)) {
            while (rsData.next()) {
                Object[] rowData = {
                    rsData.getString("MaHD") != null ? rsData.getString("MaHD") : "",
                    rsData.getString("MaDV") != null ? rsData.getString("MaDV") : "",
                    rsData.getString("TenDV") != null ? rsData.getString("TenDV") : "",
                    rsData.getString("MoTa") != null ? rsData.getString("MoTa") : "",
                    rsData.getObject("SoLuong") != null ? rsData.getInt("SoLuong") : 0,
                    rsData.getObject("DonGia") != null ? rsData.getDouble("DonGia") : 0.0,
                    rsData.getObject("TongTien") != null ? rsData.getDouble("TongTien") : 0.0,
                    rsData.getString("TrangThai") != null ? rsData.getString("TrangThai") : ""
                };
                model.addRow(rowData);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "Lỗi khi tải dữ liệu: " + e.getMessage(), 
            "Lỗi", 
            JOptionPane.ERROR_MESSAGE);
    }
}
  
    private void loadCustomerInfo() {
    try {
        // 1. Kiểm tra đăng nhập
        if (!Auth.isLogin()) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập trước!");
            return;
        }

        // 2. Lấy UserID từ Auth
        String userID = Auth.user.getUserID();

        // 3. Truy vấn SQL - Lấy tất cả hóa đơn của khách hàng
        String sql = "SELECT c.CustomerID, hd.MaHD, p.MaPT, c.FullName, " +
                   "ds.TienPhong, hd.HinhThuc, hd.TongTien, c.Phone, u.Email, hd.TrangThai " +
                   "FROM Customer c " +
                   "JOIN HoaDon hd ON c.CustomerID = hd.CustomerID " +
                   "JOIN PhongTro p ON c.MaPT = p.MaPT " +
                   "JOIN DS_PhongTro ds ON p.ID_Phong = ds.ID_Phong " +
                   "JOIN Users u ON c.UserID = u.UserID " +
                   "WHERE c.UserID = ? " +
                   "ORDER BY hd.NgayThanhToan DESC";

        // 4. Thực hiện truy vấn và lưu kết quả để sử dụng lại
        ResultSet rs = XJdbc.query(sql, userID);
        
        // Tạo model cho combobox
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        boolean hasUnpaidInvoice = false;
        
        while (rs.next()) {
            String maHD = rs.getString("MaHD");
            String trangThai = rs.getString("TrangThai");
            model.addElement(maHD);
            
            // Nếu là hóa đơn chưa đóng hoặc đang xét duyệt, hiển thị đầu tiên
            if (!hasUnpaidInvoice && (trangThai.equals("Chưa đóng") || trangThai.equals("Đang xét duyệt"))) {
                // Điền thông tin nếu tìm thấy hóa đơn chưa thanh toán/đang xét duyệt
                txtCustomerID.setText(rs.getString("CustomerID"));
                cboMaHD.setSelectedItem(maHD);
                txtMaPT.setText(rs.getString("MaPT"));
                txtFullName.setText(rs.getString("FullName"));
                txtTienPhong.setText(String.format("%,.0f", rs.getDouble("TienPhong")));
                txtTT.setText(String.format("%,.0f", rs.getDouble("TongTien")));
                txtTenNguoiDung1.setText(userID + " - " + rs.getString("FullName"));
                txtEmail1.setText(rs.getString("Email"));
                cboHT.setSelectedItem(rs.getString("HinhThuc"));

                // Hiển thị QR nếu là chuyển khoản
                String hinhThuc = rs.getString("HinhThuc");
                if ("Chuyển khoản".equals(hinhThuc)) {
                    ImageIcon qrIcon = new ImageIcon(getClass().getResource("/com/edusys/icon/qrcode.jpg"));
                    lblQR.setIcon(qrIcon);
                } else {
                    lblQR.setIcon(null);
                }
                
                hasUnpaidInvoice = true;
            }
        }
        
        // Đặt model cho combobox
        cboMaHD.setModel(model);
        
        if (!hasUnpaidInvoice) {
            // 6. Hiển thị thông báo nếu KHÔNG tìm thấy hóa đơn chưa thanh toán
            JOptionPane.showMessageDialog(this, "Không tìm thấy hóa đơn chưa thanh toán!");
            
            // Xóa dữ liệu trên các field
            txtCustomerID.setText("");
            cboMaHD.setSelectedIndex(-1);
            txtMaPT.setText("");
            txtFullName.setText("");
            txtTienPhong.setText("");
            txtTT.setText("");
            txtTenNguoiDung1.setText(userID);
            lblQR.setIcon(null);
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tải thông tin: " + e.getMessage());
        e.printStackTrace();
    }
}
    
private void loadInvoiceDetails(String maHD) {
    try {
        String sql = "SELECT c.CustomerID, p.MaPT, c.FullName, " +
                   "ds.TienPhong, hd.TongTien, c.Phone, u.Email, hd.TrangThai, hd.HinhThuc " +
                   "FROM Customer c " +
                   "JOIN HoaDon hd ON c.CustomerID = hd.CustomerID " +
                   "JOIN PhongTro p ON c.MaPT = p.MaPT " +
                   "JOIN DS_PhongTro ds ON p.ID_Phong = ds.ID_Phong " +
                   "JOIN Users u ON c.UserID = u.UserID " +
                   "WHERE hd.MaHD = ?";
        
        try (ResultSet rs = XJdbc.query(sql, maHD)) {
            if (rs.next()) {
                txtCustomerID.setText(rs.getString("CustomerID"));
                txtMaPT.setText(rs.getString("MaPT"));
                txtFullName.setText(rs.getString("FullName"));
                txtTienPhong.setText(String.format("%,.0f", rs.getDouble("TienPhong")));
                txtTT.setText(String.format("%,.0f", rs.getDouble("TongTien")));
                txtEmail1.setText(rs.getString("Email"));
                cboHT.setSelectedItem(rs.getString("HinhThuc"));
                
            }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Lỗi khi tải chi tiết hóa đơn: " + e.getMessage());
        e.printStackTrace();
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel15 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        lblDongHo = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblThanhToan = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnFirst = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        btnNext = new javax.swing.JButton();
        btnLast = new javax.swing.JButton();
        cboTT = new javax.swing.JComboBox<>();
        lblTT = new javax.swing.JLabel();
        lblThang = new javax.swing.JLabel();
        cboThang = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        cboNam = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCustomerID = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtMaPT = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtTienPhong = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cboHT = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lblQR = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtTT = new javax.swing.JTextField();
        btnXacNhan = new javax.swing.JButton();
        cboMaHD = new javax.swing.JComboBox<>();
        jPanel5 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        txtTenNguoiDung1 = new javax.swing.JLabel();
        txtEmail1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel15.setBackground(new java.awt.Color(153, 153, 255));

        jLabel18.setBackground(new java.awt.Color(0, 0, 0));
        jLabel18.setFont(new java.awt.Font("Segoe UI", 3, 26)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("THANH TOÁN");

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(198, 198, 198)
                .addComponent(jLabel18)
                .addContainerGap(256, Short.MAX_VALUE))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblTrangThai.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Info.png"))); // NOI18N
        lblTrangThai.setText("Quản lý phòng trọ_Nhóm V_Khách hàng");
        lblTrangThai.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));

        lblDongHo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Alarm.png"))); // NOI18N
        lblDongHo.setText("10:55 PM");
        lblDongHo.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 10));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        tblThanhToan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã HD", "Mã DV", "Tên DV", "Mô tả", "Số lượng", "Đơn giá", "Tổng tiền", "Trạng thái"
            }
        ));
        tblThanhToan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblThanhToanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblThanhToan);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        btnFirst.setText("|<");
        btnFirst.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFirstActionPerformed(evt);
            }
        });
        jPanel3.add(btnFirst);

        btnPrev.setText("<<");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });
        jPanel3.add(btnPrev);

        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Upload.png"))); // NOI18N
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel3.add(jButton5);

        btnNext.setText(">>");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });
        jPanel3.add(btnNext);

        btnLast.setText(">|");
        btnLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLastActionPerformed(evt);
            }
        });
        jPanel3.add(btnLast);

        cboTT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đã đóng", "Chưa đóng", "Đang xét duyệt" }));
        cboTT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTTActionPerformed(evt);
            }
        });

        lblTT.setText("Trạng thái:");

        lblThang.setText("Tháng:");

        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", " ", " " }));
        cboThang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboThangActionPerformed(evt);
            }
        });

        jLabel9.setText("Năm:");

        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        cboNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboNamActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 578, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblTT, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboTT, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblThang, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboThang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboTT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTT)
                    .addComponent(lblThang)
                    .addComponent(cboThang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Công nợ", jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("CustomerID:");

        txtCustomerID.setEditable(false);
        txtCustomerID.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCustomerID.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCustomerIDActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Mã HD:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Mã PT:");

        txtMaPT.setEditable(false);
        txtMaPT.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Full name:");

        txtFullName.setEditable(false);
        txtFullName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Tiền phòng:");

        txtTienPhong.setEditable(false);
        txtTienPhong.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Hình thức:");

        cboHT.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboHT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboHT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboHTActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Mã QR:");

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblQR, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblQR, javax.swing.GroupLayout.DEFAULT_SIZE, 166, Short.MAX_VALUE)
        );

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Tổng tiền:");

        txtTT.setEditable(false);
        txtTT.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnXacNhan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnXacNhan.setText("Xác nhận hoàn thành");
        btnXacNhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXacNhanActionPerformed(evt);
            }
        });

        cboMaHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboMaHD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboMaHDActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cboMaHD, 0, 145, Short.MAX_VALUE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(29, 29, 29)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cboHT, 0, 164, Short.MAX_VALUE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtMaPT, javax.swing.GroupLayout.DEFAULT_SIZE, 145, Short.MAX_VALUE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(29, 29, 29)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtTT, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtCustomerID, javax.swing.GroupLayout.DEFAULT_SIZE, 145, Short.MAX_VALUE))
                                .addGap(29, 29, 29)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtTienPhong, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnXacNhan, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(txtFullName))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel5)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtCustomerID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTienPhong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(cboHT, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cboMaHD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jLabel8))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMaPT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addComponent(btnXacNhan)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Xác nhận", jPanel2);

        jPanel5.setBackground(new java.awt.Color(51, 0, 102));

        jButton1.setBackground(new java.awt.Color(153, 153, 255));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Home.png"))); // NOI18N
        jButton1.setText("Trang chủ");
        jButton1.setBorderPainted(false);
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jButton1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton4.setBackground(new java.awt.Color(153, 153, 255));
        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Users.png"))); // NOI18N
        jButton4.setText("Đổi mật khẩu");
        jButton4.setBorderPainted(false);
        jButton4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(153, 153, 255));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/Numbered list.png"))); // NOI18N
        jButton3.setText("Hướng dẫn sử dụng");
        jButton3.setBorderPainted(false);
        jButton3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/edusys/icon/2.png"))); // NOI18N

        txtTenNguoiDung1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTenNguoiDung1.setForeground(new java.awt.Color(255, 255, 255));
        txtTenNguoiDung1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTenNguoiDung1.setText("Nguyễn Quốc Chim To");

        txtEmail1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail1.setForeground(new java.awt.Color(255, 255, 255));
        txtEmail1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtEmail1.setText("Onlyfans.chicongxinhgai");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 264, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtEmail1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtTenNguoiDung1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23)
                .addComponent(txtTenNguoiDung1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtEmail1)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 417, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(84, 84, 84)
                                .addComponent(lblDongHo))))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTrangThai)
                    .addComponent(lblDongHo)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblThanhToanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblThanhToanMouseClicked
        // TODO add your handling code here:
       
 jTabbedPane1.setSelectedIndex(1);
    
    // Lấy dòng được chọn
    int selectedRow = tblThanhToan.getSelectedRow();
    if (selectedRow >= 0) {
        // Lấy mã HD từ cột đầu tiên của dòng được chọn
        String maHD = tblThanhToan.getValueAt(selectedRow, 0).toString();
        
        // Chọn mã HD trong combobox
        cboMaHD.setSelectedItem(maHD);
        
        // Load thông tin chi tiết hóa đơn
        loadInvoiceDetails(maHD);
        
        // Sắp xếp dữ liệu trong bảng theo mã dịch vụ
        sortTableByMaDV(maHD);
    }
    }//GEN-LAST:event_tblThanhToanMouseClicked
private void sortTableByMaDV(String maHD) {
    DefaultTableModel model = (DefaultTableModel) tblThanhToan.getModel();
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    tblThanhToan.setRowSorter(sorter);
    
    // Tạo bộ lọc chỉ hiển thị các dòng có mã HD được chọn
    RowFilter<DefaultTableModel, Object> filter = RowFilter.regexFilter("^" + maHD + "$", 0);
    sorter.setRowFilter(filter);
    
    // Sắp xếp theo mã dịch vụ (cột 1) tăng dần
    List<RowSorter.SortKey> sortKeys = new ArrayList<>();
    sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));
    sorter.setSortKeys(sortKeys);
}
    private void btnXacNhanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXacNhanActionPerformed
        // TODO add your handling code here:
        xacnhan();
    }//GEN-LAST:event_btnXacNhanActionPerformed

    private void txtCustomerIDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerIDActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCustomerIDActionPerformed

    private void cboHTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboHTActionPerformed
        hinhthuc();
    
    }//GEN-LAST:event_cboHTActionPerformed

    private void btnFirstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFirstActionPerformed
        // TODO add your handling code here:
        navigateBtns("first");
    }//GEN-LAST:event_btnFirstActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        // TODO add your handling code here:
        navigateBtns("prev");
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        // TODO add your handling code here:
        navigateBtns("next");
    }//GEN-LAST:event_btnNextActionPerformed

    private void btnLastActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLastActionPerformed
        // TODO add your handling code here:
        navigateBtns("last");
    }//GEN-LAST:event_btnLastActionPerformed

    private void cboTTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTTActionPerformed
     filterData();
    }//GEN-LAST:event_cboTTActionPerformed

    private void cboThangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboThangActionPerformed
        // TODO add your handling code here:
        filterData();
    }//GEN-LAST:event_cboThangActionPerformed

    private void cboNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboNamActionPerformed
        // TODO add your handling code here:
        filterData();
    }//GEN-LAST:event_cboNamActionPerformed

    private void cboMaHDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboMaHDActionPerformed
        // TODO add your handling code here:
        String selectedMaHD = (String) cboMaHD.getSelectedItem();
        if (selectedMaHD != null) {
            loadInvoiceDetails(selectedMaHD);
        }
    }//GEN-LAST:event_cboMaHDActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        Khach_JFrame();
        new Khach_JFrame().setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        openDoiMK();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        openKhach_HuongDan();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
          
 jTabbedPane1.setSelectedIndex(1);
    
    // Lấy dòng được chọn
    int selectedRow = tblThanhToan.getSelectedRow();
    if (selectedRow >= 0) {
        // Lấy mã HD từ cột đầu tiên của dòng được chọn
        String maHD = tblThanhToan.getValueAt(selectedRow, 0).toString();
        
        // Chọn mã HD trong combobox
        cboMaHD.setSelectedItem(maHD);
        
        // Load thông tin chi tiết hóa đơn
        loadInvoiceDetails(maHD);
        
        // Sắp xếp dữ liệu trong bảng theo mã dịch vụ
        sortTableByMaDV(maHD);
    }
    }//GEN-LAST:event_jButton5ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Khach_JDialog_ThanhToan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Khach_JDialog_ThanhToan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Khach_JDialog_ThanhToan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Khach_JDialog_ThanhToan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
      java.awt.EventQueue.invokeLater(new Runnable() {
    public void run() {
        // Tạo instance của dialog
        Khach_JDialog_ThanhToan dialog = new Khach_JDialog_ThanhToan(new javax.swing.JFrame(), true);
        
        // Thêm WindowListener nếu cần
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // Xử lý khi đóng dialog
                System.exit(0); // Chỉ dùng nếu đây là cửa sổ chính
            }
        });
        
        dialog.setVisible(true);
    }
});
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnFirst;
    private javax.swing.JButton btnLast;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnXacNhan;
    private javax.swing.JComboBox<String> cboHT;
    private javax.swing.JComboBox<String> cboMaHD;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JComboBox<String> cboTT;
    private javax.swing.JComboBox<String> cboThang;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblDongHo;
    private javax.swing.JLabel lblQR;
    private javax.swing.JLabel lblTT;
    private javax.swing.JLabel lblThang;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTable tblThanhToan;
    private javax.swing.JTextField txtCustomerID;
    private javax.swing.JLabel txtEmail1;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtMaPT;
    private javax.swing.JTextField txtTT;
    private javax.swing.JLabel txtTenNguoiDung1;
    private javax.swing.JTextField txtTienPhong;
    // End of variables declaration//GEN-END:variables
void openDoiMK() {
       X_DoiMatKhauJDialog congNoDialog = new X_DoiMatKhauJDialog(this, true);
       congNoDialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
       congNoDialog.setLocationRelativeTo(this);
       congNoDialog.setVisible(true);
   }
        void Khach_JFrame() {
       this.dispose();
  }

void openKhach_HuongDan() {
       Khach_JDialog_HuongDan HopDong_KhachDialog = new Khach_JDialog_HuongDan(this, true);
       HopDong_KhachDialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
       HopDong_KhachDialog.setLocationRelativeTo(this);
       HopDong_KhachDialog.setVisible(true);
   }

    void startDongHo(){
        SimpleDateFormat formater = new SimpleDateFormat("hh:mm:ss a");
        new Timer(1000, (ActionEvent e) -> {
            lblDongHo.setText(formater.format(new Date()));
        }).start();
    }
 private int row = -1;
    private void xacnhan() {
    String hinhThuc = (String) cboHT.getSelectedItem(); // Lấy hình thức từ combobox
    String maHD = (String) cboMaHD.getSelectedItem();
    
    if (maHD == null || maHD.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần thanh toán!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try {
        // Kiểm tra trạng thái hóa đơn
        String sqlCheck = "SELECT TrangThai FROM HoaDon WHERE MaHD = ?";
        try (ResultSet rs = XJdbc.query(sqlCheck, maHD)) {
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã hóa đơn cần thanh toán!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String trangThai = rs.getString(1);
            
            if ("Đã đóng".equals(trangThai)) {
                // Xử lý cho trường hợp đã đóng (cả tiền mặt và chuyển khoản)
                JOptionPane.showMessageDialog(this, 
                    "Không tìm thấy mã hóa đơn cần thanh toán!", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
                lblQR.setIcon(null);
                lblQR.setText("");
                return;
            }
            
            // Xử lý chuyển khoản cho trạng thái chưa đóng/đang xét duyệt
            if ("Chuyển khoản".equals(hinhThuc)) {
                try {
                    ImageIcon qrIcon = new ImageIcon(getClass().getResource("/com/edusys/icon/qrcode.jpg"));
                    Image scaledImg = qrIcon.getImage().getScaledInstance(lblQR.getWidth(), lblQR.getHeight(), Image.SCALE_SMOOTH);
                    lblQR.setIcon(new ImageIcon(scaledImg));
                    lblQR.setText("");
                    
                    if ("Chưa đóng".equals(trangThai)) {
                        String sqlUpdate = "UPDATE HoaDon SET TrangThai = N'Đang xét duyệt' WHERE MaHD = ?";
                        XJdbc.update(sqlUpdate, maHD);
                    }
                    
                    JOptionPane.showMessageDialog(this, 
                        "Vui lòng quét mã QR để thanh toán", 
                        "Hướng dẫn", 
                        JOptionPane.INFORMATION_MESSAGE);
                        
                } catch (Exception e) {
                    lblQR.setText("Lỗi tải QR!");
                    JOptionPane.showMessageDialog(this, 
                        "Không tìm thấy ảnh QR!", 
                        "Lỗi", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } 
            // Xử lý tiền mặt cho trạng thái chưa đóng/đang xét duyệt
            else if ("Tiền mặt".equals(hinhThuc)) {
                lblQR.setIcon(null);
                lblQR.setText("");
                
                if ("Đang xét duyệt".equals(trangThai)) {
                    JOptionPane.showMessageDialog(this, 
                        "Đang trong quá trình xét duyệt", 
                        "Thông báo", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "<html><body style='width: 270px;'><center><b>💬 Vui lòng chờ!</b></center><br>"
                        + "<font color='red'><b>Thời gian thu tiền sẽ là mỗi đầu tháng</b></font><br>" 
                        + "🏠 Nhân viên sẽ đi thu tiền trong khung giờ sau:<br>"
                        + "🕰️ <font color='blue'><b>Buổi sáng:</b> 6h - 10h</font><br>"
                        + "🕰️ <font color='blue'><b>Buổi tối:</b> 18h - 22h</font><br><br>"       
                        + "<b>📌 Lưu ý:</b> Vui lòng chuẩn bị tiền mặt để thanh toán thuận tiện hơn.</body></html>",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
        
        loadDataAndUpdateYears();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Lỗi hệ thống: " + e.getMessage(), 
            "Lỗi", 
            JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

private void hinhthuc() {
  String hinhThuc = (String) cboHT.getSelectedItem();  
}

private void navigateBtns(String btnS) {
        if (tblThanhToan.getRowCount() == 0) {
            return; // Nếu bảng trống, không làm gì
        }

        switch (btnS) {
            case "first":
                row = 0;
                break;
            case "prev":
                if (row > 0) {
                    row--;
                }
                break;
            case "next":
                if (row < tblThanhToan.getRowCount() - 1) {
                    row++;
                }
                break;
            case "last":
                row = tblThanhToan.getRowCount() - 1;
                break;
            default:
                throw new AssertionError();
        }
        updateSelectedRow();
    }
private void updateSelectedRow() {
        if (row >= 0 && row < tblThanhToan.getRowCount()) {
            tblThanhToan.setRowSelectionInterval(row, row);
            tblThanhToan.scrollRectToVisible(new Rectangle(tblThanhToan.getCellRect(row, 0, true)));
        }
    }

private void cbotrangthai() {
   String selectedStatus = (String) cboTT.getSelectedItem();
    DefaultTableModel model = (DefaultTableModel) tblThanhToan.getModel();
    
    // Tạo RowSorter để lọc dữ liệu
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    tblThanhToan.setRowSorter(sorter);
    
    if ("Tất cả".equals(selectedStatus)) {
        // Hiển thị tất cả các dòng
        sorter.setRowFilter(null);
    } else {
        // Lọc theo trạng thái được chọn (cột Trạng thái là cột số 7)
        RowFilter<DefaultTableModel, Object> filter = RowFilter.regexFilter("^" + selectedStatus + "$", 7);
        sorter.setRowFilter(filter);
    } 
}

private void filterData() {
    String selectedStatus = (String) cboTT.getSelectedItem();
    String selectedMonth = (String) cboThang.getSelectedItem();
    String selectedYear = (String) cboNam.getSelectedItem();
    
    // Handle null or "Tất cả" for year
    int yearFilter = (selectedYear == null || selectedYear.equals("Tất cả")) ? 0 : Integer.parseInt(selectedYear);
    int monthFilter = selectedMonth.equals("Tất cả") ? 0 : Integer.parseInt(selectedMonth.replace("Tháng ", ""));
    
    DefaultTableModel model = (DefaultTableModel) tblThanhToan.getModel();
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    tblThanhToan.setRowSorter(sorter);
    
    List<RowFilter<Object, Object>> filters = new ArrayList<>();
    
    // Lọc theo trạng thái
    if (!"Tất cả".equals(selectedStatus)) {
        filters.add(RowFilter.regexFilter("^" + selectedStatus + "$", 7));
    }
    
    // Lọc theo tháng/năm
    if (monthFilter != 0 || yearFilter != 0) {
        filters.add(new RowFilter<Object, Object>() {
            @Override
            public boolean include(RowFilter.Entry<? extends Object, ? extends Object> entry) {
                try {
                    String maHD = (String) entry.getValue(0);
                    String sql = "SELECT MONTH(NgayThanhToan) as month, YEAR(NgayThanhToan) as year "
                               + "FROM HoaDon WHERE MaHD = ?";
                    ResultSet rs = XJdbc.query(sql, maHD);
                    if (rs.next()) {
                        int month = rs.getInt("month");
                        int year = rs.getInt("year");
                        
                        boolean monthMatch = (monthFilter == 0) || (month == monthFilter);
                        boolean yearMatch = (yearFilter == 0) || (year == yearFilter);
                        
                        return monthMatch && yearMatch;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });
    }
    
    if (filters.isEmpty()) {
    sorter.setRowFilter(null);  // Không áp dụng bộ lọc nếu không có
} else {
    sorter.setRowFilter(RowFilter.andFilter(filters));  // Áp dụng bộ lọc kết hợp
}
}

}
