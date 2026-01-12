/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.edusys.thongke;

import com.edusys.utils.XJdbc;
import java.awt.BorderLayout;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.BorderLayout;
import java.awt.Dimension;
import com.edusys.utils.XJdbc;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Paint;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 *
 * @author Admin
 */
public class TKTongHop extends javax.swing.JPanel {
     private DefaultTableModel model;
    public TKTongHop() {
        initComponents();
        initCustomComponents();
        loadYears();
        createOverviewChart();
    }
       private void initCustomComponents() {
        // Set up table model
        model = (DefaultTableModel) jTable1.getModel();
        model.setColumnIdentifiers(new String[]{"Mã PT", "CustomerID", "Thành tiền", "Trạng thái"});
        
        // Set layout for chart panel
        jPanel1.setLayout(new BorderLayout());
        
        // Thêm các trạng thái vào combobox
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[] { "Tất cả", "Đã đóng", "Chưa đóng", "Đang xét duyệt" }));
    }
    
    // ... (các phương thức loadYears(), createOverviewChart() giữ nguyên)

    private void loadDataTable(String thang, String nam, String trangThai) {
        try {
            model.setRowCount(0);
            String sql = "SELECT p.MaPT, c.CustomerID, h.TongTien, h.TrangThai " +
                         "FROM HoaDon h " +
                         "JOIN Customer c ON h.CustomerID = c.CustomerID " +
                         "JOIN PhongTro p ON c.MaPT = p.MaPT " +
                         "WHERE MONTH(h.NgayThanhToan) = ? AND YEAR(h.NgayThanhToan) = ? ";
            
            // Thêm điều kiện trạng thái nếu không phải "Tất cả"
            if (!"Tất cả".equals(trangThai)) {
                sql += "AND h.TrangThai = ? ";
            }
            
            // Thực hiện truy vấn
            ResultSet rs;
            if (!"Tất cả".equals(trangThai)) {
                rs = XJdbc.query(sql, thang, nam, trangThai);
            } else {
                rs = XJdbc.query(sql, thang, nam);
            }
            
            // Đổ dữ liệu vào bảng
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaPT"),
                    rs.getString("CustomerID"),
                    String.format("%,.0f", rs.getDouble("TongTien")),
                    rs.getString("TrangThai")
                });
            }
            
            // Cập nhật số lượng phòng
            lblSoLuongPhong.setText("Số lượng phòng: " + model.getRowCount());
            
        } catch (SQLException ex) {
            Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void calculateRevenue(String thang, String nam, String trangThai) {
        try {
            // Xử lý theo trạng thái được chọn
            if ("Đã đóng".equals(trangThai)) {
                jLabel4.setText("Tổng doanh thu/tháng");
                label.setText("Tổng doanh thu/năm");
                
                // Tính doanh thu tháng
                String sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                             "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
                             "AND TrangThai = N'Đã đóng'";
                ResultSet rs = XJdbc.query(sql, thang, nam);
                if (rs.next()) {
                    doanhThuThang.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuThang.setText("0 VNĐ");
                }
                
                // Tính doanh thu năm
                sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                      "WHERE YEAR(NgayThanhToan) = ? AND TrangThai = N'Đã đóng'";
                rs = XJdbc.query(sql, nam);
                if (rs.next()) {
                    doanhThuNam.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuNam.setText("0 VNĐ");
                }
                
            } else if ("Chưa đóng".equals(trangThai)) {
                jLabel4.setText("Tổng thất thoát/tháng");
                label.setText("Tổng thất thoát/năm");
                
                // Tính thất thoát tháng
                String sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                             "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
                             "AND TrangThai = N'Chưa đóng'";
                ResultSet rs = XJdbc.query(sql, thang, nam);
                if (rs.next()) {
                    doanhThuThang.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuThang.setText("0 VNĐ");
                }
                
                // Tính thất thoát năm
                sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                      "WHERE YEAR(NgayThanhToan) = ? AND TrangThai = N'Chưa đóng'";
                rs = XJdbc.query(sql, nam);
                if (rs.next()) {
                    doanhThuNam.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuNam.setText("0 VNĐ");
                }
                
            } else if ("Đang xét duyệt".equals(trangThai)) {
                jLabel4.setText("Chưa kiểm tra/tháng");
                label.setText("Chưa kiểm tra/năm");
                
                // Tính tiền đang xét duyệt tháng
                String sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                             "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
                             "AND TrangThai = N'Đang xét duyệt'";
                ResultSet rs = XJdbc.query(sql, thang, nam);
                if (rs.next()) {
                    doanhThuThang.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuThang.setText("0 VNĐ");
                }
                
                // Tính tiền đang xét duyệt năm
                sql = "SELECT SUM(TongTien) AS TongTien FROM HoaDon " +
                      "WHERE YEAR(NgayThanhToan) = ? AND TrangThai = N'Đang xét duyệt'";
                rs = XJdbc.query(sql, nam);
                if (rs.next()) {
                    doanhThuNam.setText(String.format("%,.0f VNĐ", rs.getDouble("TongTien")));
                } else {
                    doanhThuNam.setText("0 VNĐ");
                }
                
            } else { // Trường hợp "Tất cả"
                jLabel4.setText("Tiền theo tháng");
                label.setText("Tiền theo năm");
                doanhThuThang.setText("0 VNĐ");
                doanhThuNam.setText("0 VNĐ");
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // ... (phần initComponents() giữ nguyên)

    

    private void loadYears() {
        try {
            ResultSet rs = XJdbc.query("SELECT DISTINCT YEAR(NgayThanhToan) AS Nam FROM HoaDon ORDER BY Nam DESC");
            nam.removeAllItems();
            while (rs.next()) {
                nam.addItem(rs.getString("Nam"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
private void loadDataTable(String thang, String nam) {
        try {
            model.setRowCount(0);
            String sql = "SELECT p.MaPT, c.CustomerID, h.TongTien " +
                         "FROM HoaDon h " +
                         "JOIN Customer c ON h.CustomerID = c.CustomerID " +
                         "JOIN PhongTro p ON c.MaPT = p.MaPT " +
                         "WHERE MONTH(h.NgayThanhToan) = ? AND YEAR(h.NgayThanhToan) = ? " +
                         "AND h.TrangThai = N'Đã đóng'";
            ResultSet rs = XJdbc.query(sql, thang, nam);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaPT"),
                    rs.getString("CustomerID"),
                    String.format("%,.0f", rs.getDouble("TongTien"))
                });
            }
            
            // Count unpaid rooms
            sql = "SELECT COUNT(DISTINCT p.MaPT) AS SoPhongChuaDong " +
                  "FROM PhongTro p " +
                  "JOIN Customer c ON p.MaPT = c.MaPT " +
                  "JOIN HoaDon h ON c.CustomerID = h.CustomerID " +
                  "WHERE MONTH(h.NgayThanhToan) = ? AND YEAR(h.NgayThanhToan) = ? " +
                  "AND h.TrangThai = N'Chưa đóng'";
            rs = XJdbc.query(sql, thang, nam);
            if (rs.next()) {
                txtSoPhongChuaDong.setText(rs.getString("SoPhongChuaDong"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
 
private void createOverviewChart() {
    try {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sql = "SELECT h.TrangThai, COUNT(*) as SoLuong FROM HoaDon h GROUP BY h.TrangThai";
        ResultSet rs = XJdbc.query(sql);
        
        while (rs.next()) {
            String status = rs.getString("TrangThai").trim();
            int soLuong = rs.getInt("SoLuong");
            dataset.addValue(soLuong, "Số lượng hóa đơn", status);
           
        }

        JFreeChart chart = ChartFactory.createBarChart(
            "BIỂU ĐỒ TRẠNG THÁI HÓA ĐƠN",
            "Trạng thái",
            "Số lượng",
            dataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );

        // Gán renderer tùy chỉnh
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = new CustomRenderer(); // Dùng renderer tùy chỉnh theo cột
        plot.setRenderer(renderer);
//        
//        for (int i = 0; i < dataset.getRowCount(); i++) {
//            String seriesKey = (String) dataset.getRowKey(i);
//            switch (seriesKey.trim()) {
//                case "Số lượng hóa đơn đã đóng":
//                    renderer.setSeriesPaint(i, Color.GREEN);
//                    break;
//                case "Số lượng hóa đơn chưa đóng":
//                    renderer.setSeriesPaint(i, Color.RED);
//                    break;
//                case "Số lượng hóa đơn đang xét duyệt":
//                    renderer.setSeriesPaint(i, Color.YELLOW);
//                    break;
//                default:
//                    renderer.setSeriesPaint(i, Color.GRAY);
//                    break;
//            }
//        }

        // Hiển thị biểu đồ
        jPanel1.removeAll();
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(500, 400));
        jPanel1.add(chartPanel, BorderLayout.CENTER);
        jPanel1.revalidate();
        jPanel1.repaint();
        
    } catch (SQLException ex) {
        Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
    }
}
class CustomRenderer extends BarRenderer {
    @Override
    public Paint getItemPaint(int row, int column) {
        String category = (String) getPlot().getDataset().getColumnKey(column);
        switch (category.trim()) {
            case "Đã đóng":
                return Color.GREEN;
            case "Chưa đóng":
                return Color.RED;
            case "Đang xét duyệt":
                return Color.YELLOW;
            default:
                return Color.BLUE;
        }
    }
}
       private void calculateRevenue(String thang, String nam) {
    try {
        // Monthly revenue
        String sql = "SELECT SUM(TongTien) AS DoanhThu FROM HoaDon " +
                     "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
                     "AND TrangThai = N'Đã đóng'";
        ResultSet rs = XJdbc.query(sql, thang, nam);
        if (rs.next()) {
            doanhThuThang.setText(String.format("%,.0f", rs.getDouble("DoanhThu")));
        }
        
        // Yearly revenue
        sql = "SELECT SUM(TongTien) AS DoanhThu FROM HoaDon " +
              "WHERE YEAR(NgayThanhToan) = ? AND TrangThai = N'Đã đóng'";
        rs = XJdbc.query(sql, nam);
        if (rs.next()) {
            doanhThuNam.setText(String.format("%,.0f", rs.getDouble("DoanhThu")));
        }
        
        // Monthly unpaid amount
        sql = "SELECT SUM(TongTien) AS MatTien FROM HoaDon " +
              "WHERE MONTH(NgayThanhToan) = ? AND YEAR(NgayThanhToan) = ? " +
              "AND TrangThai = N'Chưa đóng'";
        rs = XJdbc.query(sql, thang, nam);
        if (rs.next()) {
            double matTien = rs.getDouble("MatTien");
            txtMatTienThang.setText(String.format("%,.0f", matTien));
        } else {
            txtMatTienThang.setText("0");
        }
        
        // Yearly unpaid amount
        sql = "SELECT SUM(TongTien) AS MatTien FROM HoaDon " +
              "WHERE YEAR(NgayThanhToan) = ? " +
              "AND TrangThai = N'Chưa đóng'";
        rs = XJdbc.query(sql, nam);
        if (rs.next()) {
            double matTien = rs.getDouble("MatTien");
            txtMatTienNam.setText(String.format("%,.0f", matTien));
        } else {
            txtMatTienNam.setText("0");
        }
        
    } catch (SQLException ex) {
        Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
    }
}
//       private void createOverviewChart() {
//        try {
//            // Sử dụng DefaultPieDataset thay vì DefaultCategoryDataset
//            DefaultPieDataset dataset = new DefaultPieDataset();
//
//            String sql = "SELECT h.TrangThai, COUNT(*) as SoLuong " +
//                         "FROM HoaDon h " +
//                         "GROUP BY h.TrangThai";
//
//            ResultSet rs = XJdbc.query(sql);
//
//            while (rs.next()) {
//                // Thêm dữ liệu vào dataset cho biểu đồ tròn
//                dataset.setValue(rs.getString("TrangThai"), 
//                               rs.getInt("SoLuong"));
//            }
//
//            // Tạo biểu đồ tròn thay vì biểu đồ cột
//            JFreeChart chart = ChartFactory.createPieChart(
//                "BIỂU ĐỒ TRÒN TRẠNG THÁI DOANH THU CẢ NĂM",
//                dataset,
//                true, // bao gồm legend
//                true, // bao gồm tooltips
//                false);
//
//            // Clear old components in jPanel1
//            jPanel1.removeAll();
//
//            // Create new ChartPanel and add to jPanel1
//            ChartPanel chartPanel = new ChartPanel(chart);
//            chartPanel.setPreferredSize(new java.awt.Dimension(500, 400));
//            jPanel1.add(chartPanel, BorderLayout.CENTER);
//
//            // Update UI
//            jPanel1.revalidate();
//            jPanel1.repaint();
//
//        } catch (SQLException ex) {
//            Logger.getLogger(TKTongHop.class.getName()).log(Level.SEVERE, null, ex);
//        }
//    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        label2 = new javax.swing.JLabel();
        txtSoPhongChuaDong = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtMatTienThang = new javax.swing.JTextField();
        label1 = new javax.swing.JLabel();
        txtMatTienNam = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        thang = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        nam = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        label = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        doanhThuThang = new javax.swing.JTextField();
        doanhThuNam = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        cboTrangThai = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        btnOke = new javax.swing.JButton();
        lblSoLuongPhong = new javax.swing.JLabel();

        label2.setText("Số phòng chưa đóng");

        txtSoPhongChuaDong.setEditable(false);
        txtSoPhongChuaDong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSoPhongChuaDongActionPerformed(evt);
            }
        });

        jLabel5.setText("Tổng thất thoát/tháng");

        txtMatTienThang.setEditable(false);

        label1.setText("Tổng thất thoát/năm");

        txtMatTienNam.setEditable(false);
        txtMatTienNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMatTienNamActionPerformed(evt);
            }
        });

        setPreferredSize(new java.awt.Dimension(1303, 468));

        jLabel2.setText("Tháng");

        thang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));

        jLabel3.setText("Năm");

        nam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2010", "2011", "2012", "2013", "2014", "2015", "2016", "2017", "2018", "2019", "2020", "2021", "2022", "2023" }));
        nam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                namActionPerformed(evt);
            }
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã PT", "CustomerID", "Thành tiền", "Trạng thái"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        label.setText("Tổng doanh thu/năm");

        jLabel4.setText("Tổng doanh thu/tháng");

        doanhThuThang.setEditable(false);

        doanhThuNam.setEditable(false);
        doanhThuNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                doanhThuNamActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(102, 255, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 516, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 510, Short.MAX_VALUE)
        );

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));

        jLabel6.setText("Trạng thái");

        btnOke.setText("Tìm");
        btnOke.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOkeActionPerformed(evt);
            }
        });

        lblSoLuongPhong.setText("Số lượng phòng");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(thang, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(nam, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 308, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(label, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(doanhThuNam)
                                .addComponent(doanhThuThang, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnOke)))
                    .addComponent(lblSoLuongPhong, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(323, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(thang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3)
                            .addComponent(nam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)
                            .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(7, 7, 7)
                        .addComponent(lblSoLuongPhong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(doanhThuThang, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(label)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(doanhThuNam, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnOke))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 463, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void doanhThuNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_doanhThuNamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_doanhThuNamActionPerformed

    private void txtMatTienNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMatTienNamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMatTienNamActionPerformed

    private void txtSoPhongChuaDongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoPhongChuaDongActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoPhongChuaDongActionPerformed

    private void namActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_namActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_namActionPerformed

    private void btnOkeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOkeActionPerformed
        // TODO add your handling code here:
        String selectedMonth = thang.getSelectedItem().toString();
        String selectedYear = nam.getSelectedItem().toString();
        String selectedStatus = cboTrangThai.getSelectedItem().toString();
        
        // Load dữ liệu vào bảng
        loadDataTable(selectedMonth, selectedYear, selectedStatus);
        
        // Tính toán và hiển thị tổng doanh thu/thất thoát
        calculateRevenue(selectedMonth, selectedYear, selectedStatus);
    }//GEN-LAST:event_btnOkeActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnOke;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JTextField doanhThuNam;
    private javax.swing.JTextField doanhThuThang;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel label;
    private javax.swing.JLabel label1;
    private javax.swing.JLabel label2;
    private javax.swing.JLabel lblSoLuongPhong;
    private javax.swing.JComboBox<String> nam;
    private javax.swing.JComboBox<String> thang;
    private javax.swing.JTextField txtMatTienNam;
    private javax.swing.JTextField txtMatTienThang;
    private javax.swing.JTextField txtSoPhongChuaDong;
    // End of variables declaration//GEN-END:variables
}
