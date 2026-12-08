package com.planauto.conection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnection {
    private static Connection conn = null;
    private static final String URL = "jdbc:mysql://localhost:3306/plan_auto";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";
    private MySQLConnection() {
    }
    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            conn = null;
        }
        return conn;
    }
    public static void close() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            } finally {
                conn = null;
            }
        }
    }
}