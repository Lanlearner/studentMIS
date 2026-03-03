package com.cdd.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DeleteFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public DeleteFrame() {
        //设置窗口标题、大小和关闭操作
        setTitle("删除学生信息");
        setSize(800, 400); // 增加窗口宽度以容纳新增列
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        //创建面板并设计布局
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建表格和滚动面板，添加Email和备注列
        String[] columnNames = {"ID", "姓名", "性别", "年龄", "学院", "电话", "邮箱", "备注"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 创建按钮面板和按钮
        JPanel buttonPanel = new JPanel();
        
        JButton deleteButton = new JButton("删除");
        deleteButton.addActionListener(this::doDelete);
        buttonPanel.add(deleteButton);
        
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(panel);
        
        // 检查数据库连接是否已初始化
        if (JdbcUtil.getConnection() == null) {
            JOptionPane.showMessageDialog(this, "请先登录数据库", "错误", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        //加载学生数据
        loadStudents(null);
    }
    
    private void loadStudents(ActionEvent e) {
        tableModel.setRowCount(0); // 清空表格
        
        // 修改SQL查询语句，添加Email和备注字段
        String sql = "SELECT id, name, sex, age, dept, phone, email, remark FROM study4092.student4092";
        
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("sex"),
                    rs.getInt("age"), 
                    rs.getString("dept"),
                    rs.getString("phone"),
                    rs.getString("email"),  // 添加Email字段
                    rs.getString("remark")  // 添加备注字段
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        } catch (NullPointerException ex) {
            // 处理连接为 null 的情况
            JOptionPane.showMessageDialog(this, "数据库连接丢失，请重新登录", "错误", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }
    
    private void doDelete(ActionEvent e) {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的学生", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) studentTable.getValueAt(selectedRow, 0);
        String name = (String) studentTable.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "确定要删除学生: " + name + "?", 
            "确认删除", 
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 修改 SQL，明确库名和表名：study4092.student4092
            String sql = "DELETE FROM study4092.student4092 WHERE id = ?";
            
            try (Connection conn = JdbcUtil.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "删除成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadStudents(null);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "删除失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
