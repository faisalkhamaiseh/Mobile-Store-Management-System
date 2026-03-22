package com.mycompany.mavenproject1;

import java.sql.*;

public class Databaseconn {
    private static final String URL = "jdbc:mysql://localhost:3306/services";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "1234";
    
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                     
            
            System.out.println("Database connected successfully!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
                                e.printStackTrace();
        } catch (SQLException e) {
                         System.out.println("Connection failed!");
            e.printStackTrace();
        }
        return conn;
    }
    
    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
                           Statement stmt = conn.createStatement();
            
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
          "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(100) NOT NULL, " +
                "full_name VARCHAR(100), " +
                           "email VARCHAR(100), " +
                "phone VARCHAR(20), " +
                "user_type VARCHAR(20) NOT NULL, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            stmt.execute(createUsersTable);
            System.out.println("Users table created/verified!");
            
            String createAppointmentsTable = "CREATE TABLE IF NOT EXISTS appointments (" +
                "appointment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                          "client_id INT NOT NULL, " +
                "provider_id INT NOT NULL, " +
                "service_name VARCHAR(100), " +
                "appointment_date DATE, " +
           "appointment_time TIME, " +
                "status VARCHAR(20) DEFAULT 'pending', " +
                           "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (client_id) REFERENCES users(user_id), " +
             "FOREIGN KEY (provider_id) REFERENCES users(user_id))";
            stmt.execute(createAppointmentsTable);
            System.out.println("Appointments table created/verified!");
            
             String createPhoneListingsTable = "CREATE TABLE IF NOT EXISTS phone_listings (" +
                "listing_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "seller_id INT NOT NULL, " +
                              "brand VARCHAR(50), " +
                "model VARCHAR(50), " +
            "price DECIMAL(10,2), " +
                "phone_condition VARCHAR(20), " +
                        "description TEXT, " +
                "status VARCHAR(20) DEFAULT 'available', " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (seller_id) REFERENCES users(user_id))";
            stmt.execute(createPhoneListingsTable);
                         System.out.println("Phone listings table created/verified!");
             
                        String checkFaisal = "SELECT COUNT(*) as count FROM users WHERE username='faisal'";
            ResultSet rs = stmt.executeQuery(checkFaisal);
       rs.next();
            int count = rs.getInt("count");
            
            if (count == 0) {
                String insertFaisal = "INSERT INTO users (username, password, full_name, email, phone, user_type) " +
                        
                          "VALUES ('faisal', '1234', 'Faisal', 'faisal@repairshop.com', '0790000000', 'provider')";
                stmt.execute(insertFaisal);
                      System.out.println("Provider account 'Faisal' created successfully!");
            } else {
                               System.out.println("Provider account 'Faisal' already exists!");
            }
            
            System.out.println("Database initialization complete!");
            
           
            
            
            
            stmt.close();
            conn.close();
        } catch (SQLException e) {
                              
                                System.out.println("Error creating tables!");
            e.printStackTrace();
        }
    }
}