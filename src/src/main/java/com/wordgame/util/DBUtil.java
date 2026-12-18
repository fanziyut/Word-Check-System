package com.wordgame.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** JDBC 连接工具类：全局唯一入口，负责加载驱动、获取连接、释放资源 */
public final class DBUtil {

    // ===== 按自己的 MySQL 环境修改这里 =====
    private static final String URL = "jdbc:mysql://localhost:3306/word_db"
            + "?useSSL=false&serverTimezone=Asia/Shanghai"
            + "&allowPublicKeyRetrieval=true&characterEncoding=utf8";
    private static final String USER = "root";
    private static final String PWD = "root";
    // ======================================

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL 驱动加载失败，请检查 pom.xml 依赖");
        }
    }

    private DBUtil() {}

    /** 每次调用返回一个新连接，调用方用 try-with-resources 或自行 close */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PWD);
    }

    /** 可变参数关闭资源：Connection / PreparedStatement / ResultSet 都实现 AutoCloseable */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try { r.close(); } catch (Exception ignored) { }
            }
        }
    }

    /** 连接自检：运行该类若无异常即配置成功 */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("数据库连接成功！");
            System.out.println("数据库产品：" + conn.getMetaData().getDatabaseProductName());
            System.out.println("当前库：" + conn.getCatalog());
        } catch (SQLException e) {
            System.err.println("数据库连接失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
