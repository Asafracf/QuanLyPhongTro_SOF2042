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
public class TKTongDoanhThu extends javax.swing.JPanel {
     private DefaultTableModel model;
    public TKTongDoanhThu() {
        initComponents();
        initCustomComponents();
        loadYears();
        loadStatusComboBox();
        createOverviewChart();
    }
    
    private void initCustomComponents() {
        // Set up table model
            jPanel1.setLayout(new java.awt.BorderLayout());
    }
    
    // ... (các phương thức loadYears(), createOverviewChart() giữ nguyên)
    

    private void loadYears() {
        try {
            ResultSet rs = XJdbc.query("SELECT DISTINCT YEAR(NgayThanhToan) AS Nam FROM HoaDon ORDER BY Nam DESC");
            nam.removeAllItems();
            while (rs.next()) {
                nam.addItem(rs.getString("Nam"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(TKTongDoanhThu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
 private void loadStatusComboBox() {
        TrangThaiHoaDon.removeAllItems();
        TrangThaiHoaDon.addItem("Tất cả");
        TrangThaiHoaDon.addItem("Đã đóng");
        TrangThaiHoaDon.addItem("Chưa đóng");
        TrangThaiHoaDon.addItem("Đang xét duyệt");
    }

    private void createOverviewChart() {
        String selectedYear = (String) nam.getSelectedItem();
        String selectedStatus = (String) TrangThaiHoaDon.getSelectedItem();
        
        if (selectedYear == null || selectedStatus == null) {
            return;
        }
        
        try {
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            
            String sql = "SELECT MONTH(h.NgayThanhToan) AS Thang, SUM(h.TongTien) AS TongTien " +
                          "FROM HoaDon h " +
                          "WHERE YEAR(h.NgayThanhToan) = ? ";
            
            if (!selectedStatus.equals("Tất cả")) {
                sql += "AND h.TrangThai = N'" + selectedStatus + "' ";
            }
            
            sql += "GROUP BY MONTH(h.NgayThanhToan) " +
                   "ORDER BY Thang";
            
            ResultSet rs = XJdbc.query(sql, selectedYear);
            
            while (rs.next()) {
                int month = rs.getInt("Thang");
                double total = rs.getDouble("TongTien");
                dataset.addValue(total, "Doanh thu", "Tháng " + month);
            }
            
            JFreeChart chart = ChartFactory.createBarChart(
                "BIỂU ĐỒ DOANH THU THEO THÁNG - " + selectedYear,
                "Tháng",
                "Tổng tiền (VND)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
            );
            
            // Thiết lập màu sắc cho cột
            CategoryPlot plot = chart.getCategoryPlot();
            BarRenderer renderer = new BarRenderer();
            
            if (!selectedStatus.equals("Tất cả")) {
                switch (selectedStatus) {
                    case "Đã đóng":
                        renderer.setSeriesPaint(0, Color.GREEN);
                        break;
                    case "Chưa đóng":
                        renderer.setSeriesPaint(0, Color.RED);
                        break;
                    case "Đang xét duyệt":
                        renderer.setSeriesPaint(0, Color.YELLOW);
                        break;
                }
            } else {
                renderer.setSeriesPaint(0, Color.BLUE);
            }
            
            plot.setRenderer(renderer);
            
            // Hiển thị biểu đồ
            jPanel1.removeAll();
            ChartPanel chartPanel = new ChartPanel(chart);
            chartPanel.setPreferredSize(new java.awt.Dimension(970, 380));
            jPanel1.add(chartPanel, BorderLayout.CENTER);
            jPanel1.revalidate();
            jPanel1.repaint();
            
        } catch (SQLException ex) {
            Logger.getLogger(TKTongDoanhThu.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu: " + ex.getMessage());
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
        jLabel3 = new javax.swing.JLabel();
        nam = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        TrangThaiHoaDon = new javax.swing.JComboBox<>();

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

        jLabel3.setText("Năm");

        nam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2010", "2011", "2012", "2013", "2014", "2015", "2016", "2017", "2018", "2019", "2020", "2021", "2022", "2023" }));
        nam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                namActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(102, 255, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 293, Short.MAX_VALUE)
        );

        jLabel6.setText("Trạng thái");

        TrangThaiHoaDon.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2010", "2011", "2012", "2013", "2014", "2015", "2016", "2017", "2018", "2019", "2020", "2021", "2022", "2023" }));
        TrangThaiHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TrangThaiHoaDonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(nam, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(TrangThaiHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(539, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(nam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TrangThaiHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addComponent(jLabel4)
                .addContainerGap(359, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtMatTienNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMatTienNamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMatTienNamActionPerformed

    private void txtSoPhongChuaDongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoPhongChuaDongActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoPhongChuaDongActionPerformed

    private void namActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_namActionPerformed
        // TODO add your handling code here:
        createOverviewChart();
    }//GEN-LAST:event_namActionPerformed

    private void TrangThaiHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TrangThaiHoaDonActionPerformed
        // TODO add your handling code here:
        createOverviewChart();
    }//GEN-LAST:event_TrangThaiHoaDonActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> TrangThaiHoaDon;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel label1;
    private javax.swing.JLabel label2;
    private javax.swing.JComboBox<String> nam;
    private javax.swing.JTextField txtMatTienNam;
    private javax.swing.JTextField txtMatTienThang;
    private javax.swing.JTextField txtSoPhongChuaDong;
    // End of variables declaration//GEN-END:variables
}
