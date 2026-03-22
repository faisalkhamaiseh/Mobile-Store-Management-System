/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

/**
 *
 * @author ViVoBooK
 */
public class LogInFrame extends JFrame {
    JTextField usernameField;
   JPasswordField passwordField;
    JRadioButton clientRadio, providerRadio;

    public LogInFrame() {
         setTitle("Login Page");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

         JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null); 
        mainPanel.setBackground(new Color(230, 235, 245));

                 JLabel titleLabel = new JLabel("UniServices");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
    
        
        
        
        titleLabel.setForeground(new Color(60, 80, 140));
        titleLabel.setBounds(150, 40, 280, 45);
        mainPanel.add(titleLabel);

         JLabel subtitleLabel = new JLabel("University Services System");
                           subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(100, 120, 160));
                              
        
        
        subtitleLabel.setBounds(130, 85, 250, 25);
        mainPanel.add(subtitleLabel);

         JLabel usernameLabel = new JLabel("Username");
                      
                 usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(70, 90, 130));
      
        
        
        
        usernameLabel.setBounds(50, 150, 100, 25);
        mainPanel.add(usernameLabel);

         usernameField = new JTextField();
       
         
         
         usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
                         usernameField.setBounds(50, 180, 400, 40);
      
                         
                         
                         usernameField.setBackground(Color.WHITE);
        mainPanel.add(usernameField);

         JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                   
                       passwordLabel.setForeground(new Color(70, 90, 130));
        passwordLabel.setBounds(50, 240, 100, 25);
   mainPanel.add(passwordLabel);

                       passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
      
        
    passwordField.setBounds(50, 270, 400, 40);
        passwordField.setBackground(Color.WHITE);
    mainPanel.add(passwordField);

         JLabel loginAsLabel = new JLabel("Login As");
                          loginAsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        loginAsLabel.setForeground(new Color(70, 90, 130));
        loginAsLabel.setBounds(50, 330, 100, 25);
        mainPanel.add(loginAsLabel);

         clientRadio = new JRadioButton("Client");
        clientRadio.setFont(new Font("Arial", Font.PLAIN, 14));
                            clientRadio.setBackground(new Color(230, 235, 245));
                   
        
        
        clientRadio.setForeground(new Color(70, 90, 130));
        clientRadio.setBounds(60, 360, 120, 30);
        mainPanel.add(clientRadio);

        providerRadio = new JRadioButton("Provider");
                    
        providerRadio.setFont(new Font("Arial", Font.PLAIN, 14));
    providerRadio.setBackground(new Color(230, 235, 245));
        providerRadio.setForeground(new Color(70, 90, 130));
        providerRadio.setBounds(230, 360, 150, 30);
              providerRadio.setSelected(true);
        mainPanel.add(providerRadio);

         ButtonGroup group = new ButtonGroup();
        group.add(clientRadio);
      
        
        
        
        
        
        
        group.add(providerRadio);

         JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
      
        
        
        
        
        
        
        
        loginButton.setBounds(50, 420, 400, 45);
        loginButton.setBackground(new Color(70, 120, 200));
        loginButton.setForeground(Color.WHITE);
                          loginButton.setFocusPainted(false);
        
         
        mainPanel.add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlelogin();
            }
        });
        
        
        
        
        
         JLabel questionLabel = new JLabel("Don't have an account?");
                               
    questionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        questionLabel.setForeground(new Color(100, 120, 160));
                   
        
        questionLabel.setBounds(175, 480, 150, 20);
        mainPanel.add(questionLabel);

    
        
        
        
        
        JButton registerButton = new JButton("Register Here");
        registerButton.setFont(new Font("Arial", Font.PLAIN, 14));
    registerButton.setBounds(50, 510, 400, 40);
        registerButton.setBackground(new Color(200, 210, 230));
                      registerButton.setForeground(new Color(70, 90, 130));
        registerButton.setFocusPainted(false);
        
         
        mainPanel.add(registerButton);

         add(mainPanel);
         
         registerButton.addActionListener(new ActionListener(){
             @Override
             public void actionPerformed(ActionEvent e) {
                 RegisterFrame registerframe =new RegisterFrame();
                 registerframe.setVisible(true);
                 
             }
         
        
         
         
         
         
         });
         
         
         
         
         
    }
    private void handlelogin(){
      String username =   usernameField.getText();
               
      
                  String password =new String(passwordField.getPassword());
     String usertype = "";

if (clientRadio.isSelected()) {
    usertype = "client";
} else if (providerRadio.isSelected()) {
    usertype = "provider";
} else {
    JOptionPane.showMessageDialog(this,
        "Please select user type",
        "Error",
               
        
        
        
        JOptionPane.WARNING_MESSAGE);
    return;
}
        
        if(username.isEmpty()){
            JOptionPane.showMessageDialog(this, "please enter username ", usertype, JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(password.isEmpty()){
          
            
            
            JOptionPane.showMessageDialog(this , "please enter password !", usertype, JOptionPane.WARNING_MESSAGE);
            return;
        }
    
        try{
        Connection   conn =Databaseconn.getConnection();
            
            String query = "SELECT * FROM users WHERE username=? AND password=? AND user_type=?     ";
        PreparedStatement     pstmt = conn.prepareStatement(query);
       
        
        
        
        pstmt.setString(1, username);
            pstmt.setString(2, password);
                       pstmt.setString(3, usertype);
            
            
         ResultSet   rs = pstmt.executeQuery();
            if(rs.next()){
         username =rs.getString("username");
               
                JOptionPane.showMessageDialog(this, 
                    "Login Successful!\nWelcome, " + username, 
                    "Success", 
                           JOptionPane.INFORMATION_MESSAGE);
                
                
                 
                
                
                if (usertype.equals("client")) {

    int userId = rs.getInt("user_id");
    String usernameDB = rs.getString("username");
    String fullName = rs.getString("full_name");

    RepairShopDashboard clientframe =
        new RepairShopDashboard(userId, usernameDB, fullName);

    clientframe.setVisible(true);
                
            }else if(usertype.equals("provider"))
                    {
            ProviderDashboard provider =
    new ProviderDashboard(rs.getInt("user_id"),
                          rs.getString("username"),
                          rs.getString("full_name"));
provider.setVisible(true);
            
        }
            this.dispose();
        }
        
        else {
              
            
            JOptionPane.showMessageDialog(this, 
                "Invalid username or password!\nOr wrong user type selected.", 
                "Login Failed", 
                JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocus();
        }
           
        rs.close();
        pstmt.close();
        conn.close();
        }catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, 
            "Database Error: " + ex.getMessage(), 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
    
        
        }
        
    
  
}
    
    
    
    
    
    
    
    
    
    
    
