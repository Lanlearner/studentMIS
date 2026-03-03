package com.cdd.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InsertFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private JPanel contentPane;
    private JTextField nameTextField;
    private JTextField ageTextField;
    private JTextField deptTextField;
    private JTextField phoneTextField;
    private JTextField emailTextField; // 新增Email输入框
    private JComboBox<String> sexComboBox;
    private JTextArea remarkTextArea = new JTextArea();

    public InsertFrame() {
        //设置窗口属性
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 400); // 增加窗口高度以容纳新增字段
        setTitle("添加学生信息");
        
        //初始化面板内容
        contentPane = new JPanel();
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(new GridLayout(9, 2, 5, 5)); // 增加一行布局
        
        //添加姓名输入组件
        contentPane.add(new JLabel("姓名:"));
        nameTextField = new JTextField();
        contentPane.add(nameTextField);
        
        //添加性别选择组件
        contentPane.add(new JLabel("性别:"));
        sexComboBox = new JComboBox<>(new String[]{"男", "女"});
        contentPane.add(sexComboBox);
        
        //添加年龄输入组件
        contentPane.add(new JLabel("年龄:"));
        ageTextField = new JTextField();
        contentPane.add(ageTextField);
        
        //学院输入组件
        contentPane.add(new JLabel("学院:"));
        deptTextField = new JTextField();
        contentPane.add(deptTextField);
        
        //电话输入组件
        contentPane.add(new JLabel("电话:"));
        phoneTextField = new JTextField();
        contentPane.add(phoneTextField);
        
        //新增Email输入组件
        contentPane.add(new JLabel("邮箱:"));
        emailTextField = new JTextField();
        contentPane.add(emailTextField);
        
        //备注输入组件（带滚动条）
        contentPane.add(new JLabel("备注:"));
        JScrollPane scrollPane = new JScrollPane(remarkTextArea);
        remarkTextArea.setRows(3);
        contentPane.add(scrollPane);
        
        //添加按钮
        JButton insertButton = new JButton("添加");
        insertButton.addActionListener(this::doInsertButtonActionPerformed);
        contentPane.add(insertButton);
        
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());//关闭窗口
        contentPane.add(closeButton);
    }

    //处理添加按钮点击事件
    private void doInsertButtonActionPerformed(ActionEvent e) {
        // 获取输入数据并除去前后空格
        String name = nameTextField.getText().trim();
        String sex = (String) sexComboBox.getSelectedItem();
        String ageText = ageTextField.getText().trim();
        String dept = deptTextField.getText().trim();
        String phone = phoneTextField.getText().trim();
        String email = emailTextField.getText().trim(); // 获取Email输入
        String remark = remarkTextArea.getText().trim();
        
        // 检查必填字段（新增Email验证）
        if (name.isEmpty() || dept.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整信息（姓名、学院、电话、邮箱）!", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 验证年龄是否为有效整数
        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age > 150) {
                throw new NumberFormatException("年龄超出合理范围");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的年龄!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 验证Email格式（简单验证）
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "请输入有效的邮箱地址!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 修改后的 SQL 语句，增加Email字段
        String sql = "INSERT INTO study4092.student4092(name, sex, age, dept, phone, email, remark) VALUES(?,?,?,?,?,?,?)";
        
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            //设置SQL参数（增加Email参数）
            ps.setString(1, name);
            ps.setString(2, sex);
            ps.setInt(3, age);
            ps.setString(4, dept);
            ps.setString(5, phone);
            ps.setString(6, email); // 设置Email参数
            ps.setString(7, remark);
            
            //执行插入操作
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "添加成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            // 提取更友好的错误信息（如重复记录）
            String errorMessage = "添加失败: " + ex.getMessage();
            if (ex.getMessage().contains("Duplicate entry")) {
                errorMessage = "添加失败: 可能存在重复的记录";
            }
            JOptionPane.showMessageDialog(this, errorMessage, "错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "发生未知错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //清空所有输入字段
    private void clearFields() {
        nameTextField.setText("");
        sexComboBox.setSelectedIndex(0);
        ageTextField.setText("");
        deptTextField.setText("");
        phoneTextField.setText("");
        emailTextField.setText(""); // 清空Email字段
        remarkTextArea.setText("");
    }
}