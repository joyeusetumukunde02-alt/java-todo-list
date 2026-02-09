package com.todo.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/todo_app?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";   // change if different
    private static final String PASS = "joshua"; // change this

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
