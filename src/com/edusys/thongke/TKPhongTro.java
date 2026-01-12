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
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class TKPhongTro extends javax.swing.JPanel {
private DefaultTableModel model;
    public TKPhongTro() {
        initComponents();
        initCustomComponents();
        loadRoomStatusData();
        createOverviewChart();
        
    }



// In your initComponents() method


    private void initCustomComponents() {
        // Initialize table model
        model = (DefaultTableModel) jTable1.getModel();
        model.setColumnIdentifiers(new String[]{"ID_Phong", "MaKhu", "TrangThai"});
        jTable1.setDefaultRenderer(Object.class, new StatusCellRenderer());
    
        // Đảm bảo bảng hiển thị các dòng với màu nền
        jTable1.setOpaque(true);
        jTable1.setFillsViewportHeight(true);
        // Initialize combo box with room status options
        cboTrangThai.setModel(new DefaultComboBoxModel<>(new String[]{
            "Tất cả", "Đang sửa chữa", "Đã thuê", "Còn trống"
        }));
        
        // Set layout for chart panel
        HienBieuDo.setLayout(new BorderLayout());
        
        // Add action listeners
        btnTim.addActionListener(e -> searchRoom());
        cboTrangThai.addActionListener(e -> filterByStatus());
    }
    
    public class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // Lấy giá trị cột TrangThai (cột thứ 2, index 2)
            String status = table.getModel().getValueAt(row, 2).toString();

            // Đặt màu nền dựa trên trạng thái
            if (status.equals("Đang sửa chữa")) {
                c.setBackground(Color.RED);
                c.setForeground(Color.BLACK);
            } else if (status.equals("Đã thuê")) {
                c.setBackground(Color.GREEN);
                c.setForeground(Color.BLACK);
            } else if (status.equals("Còn trống")) {
                c.setBackground(Color.YELLOW);
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(table.getBackground());
                c.setForeground(table.getForeground());
            }

            // Nếu hàng được chọn, giữ màu selection
            if (isSelected) {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }

            return c;
        }
    }
    private void loadRoomStatusData() {
        try {
            // Load total room count
            ResultSet rs = XJdbc.query("SELECT COUNT(*) AS Total FROM DS_PhongTro");
            if (rs.next()) {
                soLuongPhong.setText("Tổng số phòng: " + rs.getInt("Total"));
            }
            
            // Load count for each status
            rs = XJdbc.query("SELECT TrangThai, COUNT(*) AS Count FROM DS_PhongTro GROUP BY TrangThai");
            while (rs.next()) {
                String status = rs.getString("TrangThai");
                int count = rs.getInt("Count");
                
                switch (status) {
                    case "Đang sửa chữa":
                        soLuongPhong1.setText("<html><font color='black' face='Segoe UI' style='font-size:9px'>Đang sửa chữa: </font><font color='red' face='Segoe UI' style='font-weight:bold'>" + count + "</font></html>");
                        break;
                    case "Đã thuê":
                        soLuongPhong2.setText("<html><font color='black' face='Segoe UI' style='font-size:9px'>Đã thuê: </font><font color='green' face='Segoe UI' style='font-weight:bold'>" + count + "</font></html>");
                        break;
                    case "Còn trống":
                        soLuongPhong3.setText("<html><font color='black' face='Segoe UI' style='font-size:9px'>Còn trống: </font><font color='yellow' face='Segoe UI' style='font-weight:bold'>" + count + "</font></html>");
                        break;
                }
            }
            
            // Load all rooms initially
            loadTableData("SELECT ID_Phong, MaKhu, TrangThai FROM DS_PhongTro");
            
        } catch (SQLException ex) {
            Logger.getLogger(TKPhongTro.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void loadTableData(String sql) {
        try {
            model.setRowCount(0); // Clear existing data
            ResultSet rs = XJdbc.query(sql);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("ID_Phong"),
                    rs.getString("MaKhu"),
                    rs.getString("TrangThai")
                });
            }
        } catch (SQLException ex) {
            Logger.getLogger(TKPhongTro.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void filterByStatus() {
        String selectedStatus = cboTrangThai.getSelectedItem().toString();
        
        if (selectedStatus.equals("Tất cả")) {
            loadTableData("SELECT ID_Phong, MaKhu, TrangThai FROM DS_PhongTro");
        } else {
            loadTableData("SELECT ID_Phong, MaKhu, TrangThai FROM DS_PhongTro WHERE TrangThai = N'" + selectedStatus + "'");
        }
    }
    
    private void searchRoom() {
        String roomId = txtTim.getText().trim();
        if (roomId.isEmpty()) {
            filterByStatus(); // If search field is empty, just filter by status
            return;
        }
        
        String selectedStatus = cboTrangThai.getSelectedItem().toString();
        String sql;
        
        if (selectedStatus.equals("Tất cả")) {
            sql = "SELECT ID_Phong, MaKhu, TrangThai FROM DS_PhongTro WHERE ID_Phong LIKE '%" + roomId + "%'";
        } else {
            sql = "SELECT ID_Phong, MaKhu, TrangThai FROM DS_PhongTro WHERE ID_Phong LIKE '%" + roomId + "%' AND TrangThai = N'" + selectedStatus + "'";
        }
        
        loadTableData(sql);
    }
    
    private void createOverviewChart() {
        try {
            DefaultPieDataset dataset = new DefaultPieDataset();
            
            // Query to get count for each status
            ResultSet rs = XJdbc.query("SELECT TrangThai, COUNT(*) AS Count FROM DS_PhongTro GROUP BY TrangThai");
            
            while (rs.next()) {
                String status = rs.getString("TrangThai");
                int count = rs.getInt("Count");
                dataset.setValue(status, count);
            }
            
            // Create pie chart
            JFreeChart chart = ChartFactory.createPieChart(
                "THỐNG KÊ TRẠNG THÁI PHÒNG",
                dataset,
                true, // legend
                true, // tooltips
                false // urls
            );
            
            // Customize colors
            org.jfree.chart.plot.PiePlot plot = (org.jfree.chart.plot.PiePlot) chart.getPlot();
            plot.setSectionPaint("Đang sửa chữa", java.awt.Color.RED);
            plot.setSectionPaint("Đã thuê", java.awt.Color.GREEN);
            plot.setSectionPaint("Còn trống", java.awt.Color.YELLOW);
            
            // Clear old chart and add new one
            HienBieuDo.removeAll();
            ChartPanel chartPanel = new ChartPanel(chart);
            chartPanel.setPreferredSize(new java.awt.Dimension(400, 400));
            HienBieuDo.add(chartPanel, BorderLayout.CENTER);
            
            // Refresh the panel
            HienBieuDo.revalidate();
            HienBieuDo.repaint();
            
        } catch (SQLException ex) {
            Logger.getLogger(TKPhongTro.class.getName()).log(Level.SEVERE, null, ex);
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

        HienBieuDo = new javax.swing.JPanel();
        btnTim = new javax.swing.JButton();
        cboTrangThai = new javax.swing.JComboBox<>();
        txtTim = new javax.swing.JTextField();
        soLuongPhong = new javax.swing.JLabel();
        soLuongPhong1 = new javax.swing.JLabel();
        soLuongPhong2 = new javax.swing.JLabel();
        soLuongPhong3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1303, 468));

        HienBieuDo.setBackground(new java.awt.Color(102, 255, 0));

        javax.swing.GroupLayout HienBieuDoLayout = new javax.swing.GroupLayout(HienBieuDo);
        HienBieuDo.setLayout(HienBieuDoLayout);
        HienBieuDoLayout.setHorizontalGroup(
            HienBieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 353, Short.MAX_VALUE)
        );
        HienBieuDoLayout.setVerticalGroup(
            HienBieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        btnTim.setText("Tìm");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        soLuongPhong.setText("Số lượng phòng");

        soLuongPhong1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        soLuongPhong1.setText("Đang sửa chữa");

        soLuongPhong2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        soLuongPhong2.setText("Đã thuê");

        soLuongPhong3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        soLuongPhong3.setText("Còn trống");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID_Phòng", "Mã khu", "Trạng thái"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtTim, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                        .addComponent(btnTim))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(soLuongPhong, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(33, 33, 33)
                .addComponent(HienBieuDo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(soLuongPhong2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(soLuongPhong3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(soLuongPhong1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(429, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(soLuongPhong2)
                        .addGap(18, 18, 18)
                        .addComponent(soLuongPhong3, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(soLuongPhong1))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(HienBieuDo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnTim)
                                .addComponent(txtTim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(soLuongPhong)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(99, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel HienBieuDo;
    private javax.swing.JButton btnTim;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel soLuongPhong;
    private javax.swing.JLabel soLuongPhong1;
    private javax.swing.JLabel soLuongPhong2;
    private javax.swing.JLabel soLuongPhong3;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
