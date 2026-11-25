
package com.mycompany.hotelreservationsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Single place that knows how to connect to MySQL.
 * Change USER / PASSWORD below (or run with -Ddb.user=... -Ddb.password=...).
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hotel_reservation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                System.getProperty("db.url", URL),
                System.getProperty("db.user", USER),
                System.getProperty("db.password", PASSWORD));
    }
}
