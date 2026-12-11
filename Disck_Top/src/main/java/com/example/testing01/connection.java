package com.example.testing01;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class connection {

    private static final String URL  = "jdbc:mysql://localhost:3306/inteligents_transport_10";
    private static final String USER = "root";
    private static final String PASS = "200516";

    private static Connection instance;

    private connection() {}

    public static Connection getConnection() throws SQLException {//in
        if (instance == null || instance.isClosed()) {
            instance = DriverManager.getConnection(URL, USER, PASS);
        }
        return instance;
    }
}

