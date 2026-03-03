package com.cdd.util;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField usernameField;//用户名输入框
    private JPasswordField passwordField;//密码输入框

    public LoginFrame() {
    	//设置窗口基本属性
        setTitle("数据库连接配置");
        setSize(300, 180);
        setLayout(new GridBagLayout());//使用GridBagLayout布局管理器
        setLocationRelativeTo(null);//窗口居中显示
        setDefaultCloseOperation(EXIT_ON_CLOSE);//关闭窗口时退出程序

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // 用户名标签和输入框
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("用户名："), gbc);//标签位置

        gbc.gridx = 1;
        usernameField = new JTextField(20);//创建20列文本框
        add(usernameField, gbc);//输入框位置

        // 添加密码标签和输入框
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("密   码："), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        add(passwordField, gbc);

        // 添加连接按钮
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton connectButton = new JButton("连接数据库");
        connectButton.addActionListener(e -> connectDatabase());
        add(connectButton, gbc);
    }

    private void connectDatabase() {
    	//获取输入的用户名和密码并去除前后空格
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        //验证输入是否为空
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名或密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 测试连接（会初始化 JdbcUtil 的状态）
            JdbcUtil.testConnection(username, password);
            // 连接成功，打开主界面
            new Main().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            // 连接失败，重置初始化状态
            JdbcUtil.setCredentials("", ""); // 清空凭证
            JdbcUtil.closeSharedConnection(); // 关闭可能的无效连接
            JOptionPane.showMessageDialog(this, "连接失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    //主方法：程序入口
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}