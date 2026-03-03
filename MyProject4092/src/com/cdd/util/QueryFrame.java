package com.cdd.util;

import com.cdd.util.JdbcUtil;
import com.cdd.util.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QueryFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField minAgeField;//最小年龄输入框
    private JTextField maxAgeField;//最大年龄输入框
    private JTable resultTable;//结果表格
    private DefaultTableModel tableModel;//表格模型

    public QueryFrame() {
        //设置窗口基本属性
        setTitle("按年龄查询学生");//窗口标题
        setSize(700, 400);//增加窗口宽度以容纳新增列
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 查询条件面板
        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        queryPanel.add(new JLabel("最小年龄:"));
        minAgeField = new JTextField(5);
        queryPanel.add(minAgeField);

        queryPanel.add(new JLabel("最大年龄:"));
        maxAgeField = new JTextField(5);
        queryPanel.add(maxAgeField);

        JButton queryButton = new JButton("查询");
        queryButton.addActionListener(this::doQuery);//绑定查询事件
        queryPanel.add(queryButton);

        panel.add(queryPanel, BorderLayout.NORTH);//添加到顶部

        // 结果表格初始化，添加邮箱列
        String[] columnNames = {"ID", "姓名", "性别", "年龄", "学院", "电话", "邮箱", "备注"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(resultTable);//添加滚动条
        panel.add(scrollPane, BorderLayout.CENTER);//添加到中央

        add(panel);//将面板添加到窗口
    }

    //处理查询按钮点击事件
    private void doQuery(ActionEvent e) {
        //解析年龄输入
        int minAge = minAgeField.getText().isEmpty() ? 0 : Integer.parseInt(minAgeField.getText());
        int maxAge = maxAgeField.getText().isEmpty() ? 100 : Integer.parseInt(maxAgeField.getText());

        // 修改 SQL 语句，指定数据库和表名
        String sql = "SELECT * FROM study4092.student4092 WHERE age BETWEEN ? AND ?";
        List<Student> students = new ArrayList<>();//存储查询结果

        try (Connection conn = JdbcUtil.getConnection();//获取数据库连接
             PreparedStatement ps = conn.prepareStatement(sql)) {

            //设置查询参数
            ps.setInt(1, minAge);
            ps.setInt(2, maxAge);

            try (ResultSet rs = ps.executeQuery()) { //执行查询并获得结果集
                while (rs.next()) {
                    //将结果集转换为student对象
                    Student student = new Student();
                    student.setId(rs.getInt("id"));
                    student.setName(rs.getString("name"));
                    student.setSex(rs.getString("sex"));
                    student.setAge(rs.getInt("age"));
                    student.setDept(rs.getString("dept"));
                    student.setPhone(rs.getString("phone"));
                    student.setEmail(rs.getString("email")); // 设置邮箱属性
                    student.setRemark(rs.getString("remark"));
                    students.add(student);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            //显示查询失败信息
            JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }

        displayResults(students);//显示查询结果
    }

    //在表格中查询结果
    private void displayResults(List<Student> students) {
        tableModel.setRowCount(0); // 清空表格

        for (Student student : students) {
            //将student对象转换为表格行数据，添加邮箱信息
            Object[] row = {
                    student.getId(),
                    student.getName(),
                    student.getSex(),
                    student.getAge(),
                    student.getDept(),
                    student.getPhone(),
                    student.getEmail(), // 显示邮箱信息
                    student.getRemark()
            };
            tableModel.addRow(row);//添加到表格模型
        }
    }
}
