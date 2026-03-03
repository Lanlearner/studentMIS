package com.cdd.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField idField;
    private JTextField nameField;
    private JComboBox<String> sexComboBox;
    private JTextField ageField;
    private JTextField deptField;
    private JTextField phoneField;
    private JTextField emailTextField; // 新增Email输入框
    private JTextArea remarkArea;

    public UpdateFrame() {
        //设置窗口基本属性
        setTitle("修改学生信息");
        setSize(400, 400); // 增加窗口高度以容纳新增字段
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(10, 2, 5, 5)); // 增加一行布局
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        //添加学生ID输入组件
        panel.add(new JLabel("学生ID:"));
        idField = new JTextField();
        panel.add(idField);

        //添加查找按钮
        JButton searchButton = new JButton("查找");
        searchButton.addActionListener(this::doSearch);
        panel.add(searchButton);
        panel.add(new JLabel()); // 占位

        //添加姓名输入组件
        panel.add(new JLabel("姓名:"));
        nameField = new JTextField();
        panel.add(nameField);

        //添加性别选择组件
        panel.add(new JLabel("性别:"));
        sexComboBox = new JComboBox<>(new String[]{"男", "女"});
        panel.add(sexComboBox);

        //添加年龄输入组件
        panel.add(new JLabel("年龄:"));
        ageField = new JTextField();
        panel.add(ageField);

        //添加学院输入组件
        panel.add(new JLabel("学院:"));
        deptField = new JTextField();
        panel.add(deptField);

        //添加电话输入组件
        panel.add(new JLabel("电话:"));
        phoneField = new JTextField();
        panel.add(phoneField);
        
        //新增Email输入组件
        panel.add(new JLabel("邮箱:"));
        emailTextField = new JTextField();
        panel.add(emailTextField);

        //添加备注输入组件
        panel.add(new JLabel("备注:"));
        JScrollPane scrollPane = new JScrollPane(remarkArea = new JTextArea(3, 20));
        panel.add(scrollPane);

        //添加更新按钮
        JButton updateButton = new JButton("更新");
        updateButton.addActionListener(this::doUpdate);
        panel.add(updateButton);

        //添加关闭按钮
        JButton closeButton = new JButton("关闭");
        closeButton.addActionListener(e -> dispose());
        panel.add(closeButton);

        add(panel);
    }

    //处理查找按钮点击事件
    private void doSearch(ActionEvent e) {
        String id = idField.getText().trim();
        //验证ID是否为空
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入学生ID", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 修改 SQL 表名为 study4092.student4092
        String sql = "SELECT * FROM study4092.student4092 WHERE id = ?";

        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(id));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    //填充表单字段，增加Email字段
                    nameField.setText(rs.getString("name"));
                    sexComboBox.setSelectedItem(rs.getString("sex"));
                    ageField.setText(String.valueOf(rs.getInt("age")));
                    deptField.setText(rs.getString("dept"));
                    phoneField.setText(rs.getString("phone"));
                    emailTextField.setText(rs.getString("email")); // 获取Email信息
                    remarkArea.setText(rs.getString("remark"));
                } else {
                    JOptionPane.showMessageDialog(this, "未找到该学生", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字ID", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    //处理更新按钮点击事件
    private void doUpdate(ActionEvent e) {
        //获取输入数据
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String sex = (String) sexComboBox.getSelectedItem();
        String ageText = ageField.getText().trim();
        String dept = deptField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailTextField.getText().trim(); // 获取Email输入
        String remark = remarkArea.getText().trim();

        // 输入验证，增加Email验证
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先输入学生ID并查找信息", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (name.isEmpty() || dept.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名、学院、电话和邮箱为必填项", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ageText.matches("\\d+") || Integer.parseInt(ageText) < 0) {
            JOptionPane.showMessageDialog(this, "请输入有效的年龄（非负整数）", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 验证Email格式（简单验证）
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "请输入有效的邮箱地址!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 修改 SQL 表名为 study4092.student4092，增加Email字段
        String sql = "UPDATE study4092.student4092 SET name=?, sex=?, age=?, dept=?, phone=?, email=?, remark=? WHERE id=?";

        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            //设置更新参数，增加Email参数
            ps.setString(1, name);
            ps.setString(2, sex);
            ps.setInt(3, Integer.parseInt(ageText));
            ps.setString(4, dept);
            ps.setString(5, phone);
            ps.setString(6, email); // 设置Email参数
            ps.setString(7, remark);
            ps.setInt(8, Integer.parseInt(id));

            //执行更新操作
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "更新成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "更新失败：未找到对应的学生ID", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID或年龄格式错误，请检查输入", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "更新失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        sexComboBox.setSelectedIndex(0);
        ageField.setText("");
        deptField.setText("");
        phoneField.setText("");
        emailTextField.setText(""); // 清空Email字段
        remarkArea.setText("");
    }
}
