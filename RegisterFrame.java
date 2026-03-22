package com.mycompany.mavenproject1;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class RegisterFrame extends JFrame {
    JTextField fullNameField, phoneField, emailField, usernameField;
    JPasswordField passwordField;
    
    public RegisterFrame() {
        setTitle("Used Phones - Register");
      
        
        
                      setSize(500, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel();
  panel.setLayout(null);  
        panel.setBackground(new Color(230, 235, 245));
        
        JLabel title = new JLabel("Create Account");
                  title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(60, 80, 140));
    title.setBounds(130, 30, 280, 40);
        panel.add(title);
        
        
        
        JLabel fullNameLabel = new JLabel("Full Name");
        fullNameLabel.setBounds(50, 100, 100, 25);
        panel.add(fullNameLabel);
        
        fullNameField = new JTextField();
             fullNameField.setBounds(50, 130, 400, 40);
        fullNameField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
              if (Character.isDigit(c)) {
                    e.consume();
                    JOptionPane.showMessageDialog(RegisterFrame.this, 
                              "Name cannot contain numbers!", 
                        "Input Error", 
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        panel.add(fullNameField);
        
                    JLabel phoneLabel = new JLabel("Phone");
        phoneLabel.setBounds(50, 185, 100, 25);
            panel.add(phoneLabel);
        
        phoneField = new JTextField();
      phoneField.setBounds(50, 215, 400, 40);
        panel.add(phoneField);
        
        JLabel emailLabel = new JLabel("Email");
    emailLabel.setBounds(50, 270, 100, 25);
        panel.add(emailLabel);
        
                      emailField = new JTextField();
        emailField.setBounds(50, 300, 400, 40);
        panel.add(emailField);
        
                     JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(50, 355, 100, 25);
     panel.add(usernameLabel);
        
        usernameField = new JTextField();
        usernameField.setBounds(50, 385, 400, 40);
                
        panel.add(usernameField);
       
        
        
        
        
        JLabel passwordLabel = new JLabel("Password");
                         passwordLabel.setBounds(50, 440, 100, 25);
        panel.add(passwordLabel);
        
        passwordField = new JPasswordField();
      passwordField.setBounds(50, 470, 400, 40);
        panel.add(passwordField);
        
        JButton registerBtn = new JButton("Register as Buyer/Seller");
      registerBtn.setBounds(50, 560, 400, 50);
        registerBtn.setBackground(new Color(70, 120, 200));
                      registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Arial", Font.BOLD, 16));
        
        registerBtn.addActionListener(new ActionListener() {   
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
                  }
        });
        
        panel.add(registerBtn);
        add(panel);
    }
    
    void register() {
        String fullName = fullNameField.getText().trim();
                    String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
     String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (fullName.matches(".*\\d.*")) {
            JOptionPane.showMessageDialog(this, 
                "Full name cannot contain numbers!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

                      if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || 
            username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
            "Please fill all fields!", 
                "Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

         String usertype = "client";

     String url = "jdbc:mysql://localhost:3306/Services"; 
        String user = "root";
                     String pass = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                       
                  String sql = "INSERT INTO users (username, password, full_name, phone, email, user_type) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, username);
            ps.setString(2, password);
        ps.setString(3, fullName);
            ps.setString(4, phone);
                    ps.setString(5, email);
            ps.setString(6, usertype);

            ps.executeUpdate();

            int userId;
                    ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            userId = keys.getInt(1);

            JOptionPane.showMessageDialog(this, "Registration Successful!");

             
                         new RepairShopDashboard(userId, username, fullName).setVisible(true);

            this.dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}