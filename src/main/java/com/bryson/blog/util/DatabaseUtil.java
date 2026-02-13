package com.bryson.blog.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseUtil {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.out.println("Sorry, unable to find db.properties");
            } else {
                properties.load(input);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void initializeSchema() {
        try (Connection conn = getConnection();
             InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (input == null) {
                System.out.println("Could not find schema.sql");
                return;
            }
            String schema = new String(input.readAllBytes());
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(schema);
            }
        } catch (Exception e) {
            System.err.println("Error initializing schema: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")
        );
    }
}
