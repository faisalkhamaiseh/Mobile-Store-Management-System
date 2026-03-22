package com.mycompany.mavenproject1;

public class Mavenproject1 {

    public static void main(String[] args) {
         Databaseconn.initializeDatabase();
        
         LogInFrame loginframe = new LogInFrame();
        loginframe.setVisible(true);
    }
}