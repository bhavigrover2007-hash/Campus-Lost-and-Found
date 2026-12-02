
package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/campus_lost_found";

    private static final String USER = "root";

    public static Connection getConnection() {

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            System.out.println("Database password is not configured.");
            return null;
        }

        try {
            return DriverManager.getConnection(URL, USER, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
