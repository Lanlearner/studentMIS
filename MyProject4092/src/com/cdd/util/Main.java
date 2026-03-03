package com.cdd.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.SQLException;

public class Main extends JFrame {
    private static final long serialVersionUID = 1L;

    public Main() {
    	//设置窗口基本属性
        setTitle("学生信息管理系统");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);//窗口居中显示
        
        //创建面板并设计布局（5列1行，水平、垂直间距10）
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));//设置边距

        //创建功能按钮数组
        JButton[] buttons = {
            new JButton("添加学生信息"),
            new JButton("按年龄查询学生"),
            new JButton("修改学生信息"),
            new JButton("删除学生信息"),
            new JButton("退出系统")
        };

        //为按钮添加事件监听器
        buttons[0].addActionListener(this::openInsertFrame);
        buttons[1].addActionListener(this::openQueryFrame);
        buttons[2].addActionListener(this::openUpdateFrame);
        buttons[3].addActionListener(this::openDeleteFrame);
        buttons[4].addActionListener(e -> {
            // 退出时关闭共享数据库连接
            JdbcUtil.closeSharedConnection();
            System.exit(0);
        });

        for (JButton btn : buttons) panel.add(btn);
        add(panel);
    }

    //打开学生信息窗口
    private void openInsertFrame(ActionEvent e) {
        if (checkConnection()) {
            new InsertFrame().setVisible(true);
        }
    }

    //打开按年龄查询窗口
    private void openQueryFrame(ActionEvent e) {
        if (checkConnection()) {
            new QueryFrame().setVisible(true);
        }
    }

    //打开修改学生窗口
    private void openUpdateFrame(ActionEvent e) {
        if (checkConnection()) {
            new UpdateFrame().setVisible(true);
        }
    }

    //打开删除学生窗口
    private void openDeleteFrame(ActionEvent e) {
        if (checkConnection()) {
            new DeleteFrame().setVisible(true);
        }
    }

    // 检查连接状态（验证真实连接）
    private boolean checkConnection() {
        // 1. 先判断初始化标记
        if (!JdbcUtil.isInitialized()) {
            JOptionPane.showMessageDialog(this, "数据库未初始化，请重新登录", "错误", JOptionPane.ERROR_MESSAGE);
            new LoginFrame().setVisible(true);
            dispose();
            return false;
        }

        // 2. 测试共享连接是否可用
        try (Connection conn = JdbcUtil.getConnection()) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("连接无效");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "数据库连接异常，请重新登录", "错误", JOptionPane.ERROR_MESSAGE);
            new LoginFrame().setVisible(true);
            dispose();
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            //显示登录窗口
            new LoginFrame().setVisible(true);
        });
    }
}