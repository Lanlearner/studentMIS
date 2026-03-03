package com.cdd.util;

import java.sql.*;

public class JdbcUtil {
	//数据库连接url，指定MySQL服务器地址、端口、数据库及字符编码
    private static final String URL = "jdbc:mysql://localhost:3306/study4092?useUnicode=true&characterEncoding=utf-8";
    
    //存储当前登录的数据库用户名和密码
    private static String currentUsername;
    private static String currentPassword;
    private static Connection sharedConnection; // 共享连接对象
    
    // 标记是否初始化成功
    private static boolean isInitSuccess = false; 

    // 检查「真正的连接初始化状态」
    public static boolean isInitialized() {
        return isInitSuccess;
    }

    // 测试连接并初始化凭证、连接状态
    public static void testConnection(String username, String password) throws SQLException {
    	//使用try-with-resources自动关闭临时连接
        try (Connection conn = DriverManager.getConnection(URL, username, password)) {
            // 连接成功后保存凭证
            currentUsername = username;
            currentPassword = password;
            // 标记初始化成功
            isInitSuccess = true; 
            // 初始化共享连接
            initializeSharedConnection();
        }
    }

    // 设置当前用户名和密码
    public static void setCredentials(String username, String password) {
        currentUsername = username;
        currentPassword = password;
        // 重置初始化标记
        isInitSuccess = false; 
    }

    // 获取共享连接（确保已初始化且连接有效）
    public static Connection getConnection() {
        if (!isInitSuccess) {
            throw new IllegalStateException("数据库未初始化，请先登录");
        }
        // 如果共享连接为空或已关闭，重新创建
        if (sharedConnection == null || isConnectionClosed()) {
            initializeSharedConnection();
        }
        return sharedConnection;
    }

    // 初始化共享连接（内部方法，确保凭证已设置）
    private static void initializeSharedConnection() {
        try {
        	//加载SQL JDBC驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            sharedConnection = DriverManager.getConnection(URL, currentUsername, currentPassword);
        } catch (ClassNotFoundException | SQLException e) {
            // 初始化失败，重置标记
            isInitSuccess = false; 
            throw new RuntimeException("初始化数据库连接失败", e);
        }
    }

    // 检查连接是否已关闭
    private static boolean isConnectionClosed() {
        try {
            return sharedConnection == null || sharedConnection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    // 通用关闭资源方法（不关闭共享连接，避免影响全局）
    public static void close(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            // 只关闭非共享连接（如果有传参的话）
            if (conn != null && conn != sharedConnection) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 关闭共享连接（仅在应用退出或明确需要断开时调用）
    public static void closeSharedConnection() {
        try {
            if (sharedConnection != null && !sharedConnection.isClosed()) {
                sharedConnection.close();
                sharedConnection = null;
                // 关闭后重置初始化标记
                isInitSuccess = false; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}