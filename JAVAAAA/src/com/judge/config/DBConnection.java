package com.judge.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection gives us a connection to the MySQL database.
 *
 * Think of it like dialing a phone number to reach the database.
 * Every time we need to talk to the database, we get a connection here.
 */
public class DBConnection {

    // ─── UPDATE THESE TO MATCH YOUR MYSQL SETUP ───
    private static final String URL      = "jdbc:mysql://localhost:3306/online_judge";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "ankit1234";

    /**
     * Returns a live connection to the MySQL database.
     * Call this whenever you need to run a SQL query.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Quick test to check if DB connection works.
     * Run this once to confirm everything is set up correctly.
     */
    public static void main(String[] args) {
        System.out.println("Trying to connect to MySQL...");
        try {
            Connection conn = getConnection();
            if (conn != null) {
                System.out.println("Connected to MySQL successfully!");
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("Connection FAILED: " + e.getMessage());
            System.out.println("Fix: Check your MySQL password in DatabaseConnection.java");
        }
    }
}
