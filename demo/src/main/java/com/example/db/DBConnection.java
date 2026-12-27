package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Sửa 3 dòng này cho đúng MySQL trên máy bạn
    private static final String URL      = "jdbc:mysql://localhost:3306/bank_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "dot";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}