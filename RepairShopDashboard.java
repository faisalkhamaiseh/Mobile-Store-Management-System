package com.mycompany.mavenproject1;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import com.toedter.calendar.JDateChooser;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RepairShopDashboard extends JFrame {
    private JComboBox phoneCombo;
    private JComboBox serviceCombo;
    private JComboBox shopCombo;
    private JComboBox timeCombo;
    private JDateChooser dateChooser;
    private int userId;
    private String username;
    private String fullName;
    
     private JComboBox phoneBrandCombo;
    private JComboBox phoneModelCombo;
    private JTextField priceField;
    private JComboBox conditionCombo;
    private JTextArea descriptionArea;
    private JTextField searchField;
    private JPanel phonesListPanel;

    public RepairShopDashboard(int userId, String username, String fullName) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;

        setTitle("Used Phones - Buy, Sell & Repair");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(230, 235, 245));

        JLabel welcomeLabel = new JLabel("Welcome " + fullName);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(60, 80, 140));
        welcomeLabel.setBounds(50, 30, 350, 30);
        mainPanel.add(welcomeLabel);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBounds(850, 30, 100, 35);
        logoutButton.setBackground(new Color(200, 100, 120));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.addActionListener(e -> {
            new LogInFrame().setVisible(true);
            dispose();
        });
        mainPanel.add(logoutButton);

         JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(50, 80, 900, 570);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

         tabbedPane.addTab("Buy Phones", createBuyPanel());

         tabbedPane.addTab("Sell Phone", createSellPanel());

         tabbedPane.addTab("Book Repair", createRepairPanel());
        
         tabbedPane.addTab("My Appointments", createMyAppointmentsPanel());

        mainPanel.add(tabbedPane);
        add(mainPanel);
    }

     private JPanel createBuyPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Available Phones for Sale");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(60, 80, 140));
        title.setBounds(20, 20, 300, 30);
        panel.add(title);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(20, 70, 60, 25);
        panel.add(searchLabel);

        searchField = new JTextField();
        searchField.setBounds(80, 70, 200, 30);
        panel.add(searchField);

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(290, 70, 100, 30);
        searchButton.setBackground(new Color(70, 120, 200));
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> loadAvailablePhones());
        panel.add(searchButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBounds(400, 70, 100, 30);
        refreshButton.setBackground(new Color(80, 180, 160));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadAvailablePhones();
        });
        panel.add(refreshButton);

        phonesListPanel = new JPanel();
        phonesListPanel.setLayout(new BoxLayout(phonesListPanel, BoxLayout.Y_AXIS));
        phonesListPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(phonesListPanel);
        scrollPane.setBounds(20, 120, 850, 400);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane);

        loadAvailablePhones();

        return panel;
    }

    private void loadAvailablePhones() {
        phonesListPanel.removeAll();
        
        try (Connection conn = Databaseconn.getConnection()) {
            String searchText = searchField.getText().trim();
            String query;
            PreparedStatement pstmt;
            
            if (!searchText.isEmpty()) {
                 query = "SELECT p.*, u.full_name, u.phone FROM phone_listings p " +
                       "JOIN users u ON p.seller_id = u.user_id " +
                       "WHERE p.status = 'available' " +
                       "AND (p.brand LIKE ? OR p.model LIKE ? OR p.phone_condition LIKE ?) " +
                       "ORDER BY p.created_at DESC";
                pstmt = conn.prepareStatement(query);
                String searchPattern = "%" + searchText + "%";
                pstmt.setString(1, searchPattern);
                pstmt.setString(2, searchPattern);
                pstmt.setString(3, searchPattern);
            } else {
                 query = "SELECT p.*, u.full_name, u.phone FROM phone_listings p " +
                       "JOIN users u ON p.seller_id = u.user_id " +
                       "WHERE p.status = 'available' " +
                       "ORDER BY p.created_at DESC";
                pstmt = conn.prepareStatement(query);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                JPanel phoneCard = createPhoneCard(
                    rs.getInt("listing_id"),
                    rs.getString("brand"),
                    rs.getString("model"),
                    rs.getDouble("price"),
                    rs.getString("phone_condition"),
                    rs.getString("description"),
                    rs.getString("full_name"),
                    rs.getString("phone")
                );
                phonesListPanel.add(phoneCard);
                phonesListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            if (phonesListPanel.getComponentCount() == 0) {
                JLabel noPhones = new JLabel("No phones available for sale");
                noPhones.setFont(new Font("Arial", Font.PLAIN, 16));
                noPhones.setForeground(Color.GRAY);
                phonesListPanel.add(noPhones);
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        phonesListPanel.revalidate();
        phonesListPanel.repaint();
    }

    private JPanel createPhoneCard(int listingId, String brand, String model, double price, 
                                   String condition, String description, String sellerName, String sellerPhone) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(new Color(245, 247, 250));
        card.setPreferredSize(new Dimension(820, 120));
        card.setMaximumSize(new Dimension(820, 120));
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JLabel brandLabel = new JLabel(brand + " " + model);
        brandLabel.setFont(new Font("Arial", Font.BOLD, 16));
        brandLabel.setBounds(15, 10, 300, 25);
        card.add(brandLabel);

        JLabel priceLabel = new JLabel(price + " JD");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        priceLabel.setForeground(new Color(0, 150, 0));
        priceLabel.setBounds(15, 40, 150, 25);
        card.add(priceLabel);

        JLabel conditionLabel = new JLabel("Condition: " + condition);
        conditionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        conditionLabel.setBounds(15, 70, 200, 20);
        card.add(conditionLabel);

        JLabel descLabel = new JLabel("Description: " + description);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setBounds(220, 40, 400, 20);
        card.add(descLabel);

        JLabel sellerLabel = new JLabel("Seller: " + sellerName + " | " + sellerPhone);
        sellerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        sellerLabel.setForeground(new Color(100, 100, 100));
        sellerLabel.setBounds(220, 65, 400, 20);
        card.add(sellerLabel);

        JButton contactButton = new JButton("Contact Seller");
        contactButton.setBounds(650, 35, 150, 40);
        contactButton.setBackground(new Color(70, 120, 200));
        contactButton.setForeground(Color.WHITE);
        contactButton.setFont(new Font("Arial", Font.BOLD, 12));
        contactButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Contact Seller:\n\n" +
                "Name: " + sellerName + "\n" +
                "Phone: " + sellerPhone + "\n\n" +
                "Please call or message the seller to arrange purchase.",
                "Contact Information",
                JOptionPane.INFORMATION_MESSAGE);
        });
        card.add(contactButton);

        return card;
    }

     private JPanel createSellPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("List Your Phone for Sale");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(60, 80, 140));
        title.setBounds(20, 20, 300, 30);
        panel.add(title);

        JLabel brandLabel = new JLabel("Brand:");
        brandLabel.setBounds(20, 70, 100, 25);
        panel.add(brandLabel);

        String[] brands = {"iPhone", "Samsung", "Xiaomi", "Huawei", "Oppo", "OnePlus", "Google Pixel", "Other"};
        phoneBrandCombo = new JComboBox(brands);
        phoneBrandCombo.setBounds(20, 100, 250, 40);
        panel.add(phoneBrandCombo);

        JLabel modelLabel = new JLabel("Model:");
        modelLabel.setBounds(300, 70, 100, 25);
        panel.add(modelLabel);

        phoneModelCombo = new JComboBox();
        phoneModelCombo.setBounds(300, 100, 250, 40);
        updateModels();
        phoneBrandCombo.addActionListener(e -> updateModels());
        panel.add(phoneModelCombo);

        JLabel priceLabel = new JLabel("Price (JD):");
        priceLabel.setBounds(20, 160, 100, 25);
        panel.add(priceLabel);

        priceField = new JTextField();
        priceField.setBounds(20, 190, 250, 40);
        panel.add(priceField);

        JLabel conditionLabel = new JLabel("Condition:");
        conditionLabel.setBounds(300, 160, 100, 25);
        panel.add(conditionLabel);

        String[] conditions = {"Excellent", "Very Good", "Good", "Fair", "Poor"};
        conditionCombo = new JComboBox(conditions);
        conditionCombo.setBounds(300, 190, 250, 40);
        panel.add(conditionCombo);

        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(20, 250, 150, 25);
        panel.add(descLabel);

        descriptionArea = new JTextArea("Describe your phone...");
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBounds(20, 280, 530, 100);
        panel.add(descScroll);

        JButton listButton = new JButton("List Phone for Sale");
        listButton.setBounds(20, 400, 530, 50);
        listButton.setBackground(new Color(0, 150, 0));
        listButton.setForeground(Color.WHITE);
        listButton.setFont(new Font("Arial", Font.BOLD, 16));
        listButton.addActionListener(e -> listPhoneForSale());
        panel.add(listButton);

         JLabel myListingsLabel = new JLabel("My Listings");
        myListingsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        myListingsLabel.setBounds(600, 70, 150, 25);
        panel.add(myListingsLabel);

        JPanel myListingsPanel = new JPanel();
        myListingsPanel.setLayout(new BoxLayout(myListingsPanel, BoxLayout.Y_AXIS));
        myListingsPanel.setBackground(Color.WHITE);

        JScrollPane myListingsScroll = new JScrollPane(myListingsPanel);
        myListingsScroll.setBounds(600, 100, 270, 350);
        myListingsScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(myListingsScroll);

        loadMyListings(myListingsPanel);

        return panel;
    }

    private void updateModels() {
        phoneModelCombo.removeAllItems();
        String selectedBrand = (String) phoneBrandCombo.getSelectedItem();
        
        if ("iPhone".equals(selectedBrand)) {
            String[] models = {"14 Pro Max", "14 Pro", "14", "13 Pro Max", "13", "12", "11", "XS", "X"};
            for (String model : models) phoneModelCombo.addItem(model);
        } else if ("Samsung".equals(selectedBrand)) {
            String[] models = {"Galaxy S23 Ultra", "Galaxy S23", "Galaxy S22", "Galaxy A54", "Galaxy A34", "Galaxy Note 20"};
            for (String model : models) phoneModelCombo.addItem(model);
        } else if ("Xiaomi".equals(selectedBrand)) {
            String[] models = {"13 Pro", "12", "Redmi Note 12", "Redmi Note 11", "Poco X5"};
            for (String model : models) phoneModelCombo.addItem(model);
        } else {
            phoneModelCombo.addItem("Other Model");
        }
    }

    private void listPhoneForSale() {
        String brand = (String) phoneBrandCombo.getSelectedItem();
        String model = (String) phoneModelCombo.getSelectedItem();
        String priceStr = priceField.getText().trim();
        String condition = (String) conditionCombo.getSelectedItem();
        String description = descriptionArea.getText().trim();

        if (brand == null || model == null || priceStr.isEmpty() || condition == null || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Databaseconn.getConnection()) {
            String query = "INSERT INTO phone_listings (seller_id, brand, model, price, phone_condition, description, status) " +
                          "VALUES (?, ?, ?, ?, ?, ?, 'available')";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            pstmt.setString(2, brand);
            pstmt.setString(3, model);
            pstmt.setDouble(4, price);
            pstmt.setString(5, condition);
            pstmt.setString(6, description);

            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Phone listed successfully!\n\n" +
                "Brand: " + brand + "\n" +
                "Model: " + model + "\n" +
                "Price: " + price + " JD",
                "Success", JOptionPane.INFORMATION_MESSAGE);

            priceField.setText("");
            descriptionArea.setText("");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error listing phone: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void loadMyListings(JPanel panel) {
        panel.removeAll();
        
        try (Connection conn = Databaseconn.getConnection()) {
            String query = "SELECT * FROM phone_listings WHERE seller_id = ? ORDER BY created_at DESC";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                JPanel listingCard = new JPanel();
                listingCard.setLayout(new BoxLayout(listingCard, BoxLayout.Y_AXIS));
                listingCard.setBackground(new Color(245, 247, 250));
                listingCard.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
                
                JLabel nameLabel = new JLabel(rs.getString("brand") + " " + rs.getString("model"));
                nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
                listingCard.add(nameLabel);
                
                JLabel priceLabel = new JLabel(rs.getDouble("price") + " JD");
                priceLabel.setForeground(new Color(0, 150, 0));
                listingCard.add(priceLabel);
                
                JLabel statusLabel = new JLabel("Status: " + rs.getString("status"));
                statusLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                listingCard.add(statusLabel);
                
                panel.add(listingCard);
                panel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        panel.revalidate();
        panel.repaint();
    }

     private JPanel createRepairPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Book Repair Service");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(60, 80, 140));
        title.setBounds(20, 20, 250, 30);
        panel.add(title);

        JLabel phoneLabel = new JLabel("Phone Type:");
        phoneLabel.setBounds(20, 70, 100, 25);
        panel.add(phoneLabel);

        String[] phones = {
            "iPhone 14 Pro Max", "iPhone 13", "Samsung Galaxy S23",
            "Samsung Galaxy A54", "Xiaomi Redmi Note 12", "Google Pixel 7", "OnePlus 11"
        };
        phoneCombo = new JComboBox(phones);
        phoneCombo.setBounds(20, 100, 260, 40);
        panel.add(phoneCombo);

        JLabel serviceLabel = new JLabel("Service Type:");
        serviceLabel.setBounds(320, 70, 100, 25);
        panel.add(serviceLabel);

        String[] services = {
            "Screen Repair - 50 JD", "Battery Replacement - 30 JD",
            "Software Issue - 20 JD", "Water Damage - 80 JD",
            "Full Diagnostic - 15 JD", "Cleaning & Maintenance - 10 JD"
        };
        serviceCombo = new JComboBox(services);
        serviceCombo.setBounds(320, 100, 260, 40);
        panel.add(serviceCombo);

        JLabel shopLabel = new JLabel("Repair Shop:");
        shopLabel.setBounds(20, 160, 100, 25);
        panel.add(shopLabel);

        shopCombo = new JComboBox();
        shopCombo.setBounds(20, 190, 560, 40);
        loadRepairShops();
        panel.add(shopCombo);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setBounds(20, 250, 100, 25);
        panel.add(dateLabel);

        dateChooser = new JDateChooser();
        dateChooser.setBounds(20, 280, 250, 40);
        dateChooser.setMinSelectableDate(new Date());
        dateChooser.setDateFormatString("yyyy-MM-dd");
        panel.add(dateChooser);

        JLabel timeLabel = new JLabel("Time:");
        timeLabel.setBounds(300, 250, 100, 25);
        panel.add(timeLabel);

        String[] times = {"09:00 AM", "10:00 AM", "11:00 AM", "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM"};
        timeCombo = new JComboBox(times);
        timeCombo.setBounds(300, 280, 280, 40);
        panel.add(timeCombo);

        JButton bookButton = new JButton("Book Now");
        bookButton.setBounds(20, 380, 560, 50);
        bookButton.setBackground(new Color(80, 180, 160));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 16));
        bookButton.addActionListener(e -> booking());
        panel.add(bookButton);

        return panel;
    }

    private void loadRepairShops() {
        try (Connection conn = Databaseconn.getConnection()) {
            String query = "SELECT user_id, full_name FROM users WHERE user_type = 'provider'";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int id = rs.getInt("user_id");
                String name = rs.getString("full_name");
                shopCombo.addItem(name + " (ID: " + id + ")");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void booking() {
        String selectedService = (String) serviceCombo.getSelectedItem();
        String selectedShop = (String) shopCombo.getSelectedItem();
        Date selectedDate = dateChooser.getDate();
        String selectedTime = (String) timeCombo.getSelectedItem();

        if (selectedService == null || selectedService.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a service!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedShop == null || selectedShop.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a repair shop!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedDate == null) {
            JOptionPane.showMessageDialog(this, "Please select a date!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedTime == null || selectedTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a time!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int providerId = extractProviderId(selectedShop);
        if (providerId == -1) {
            JOptionPane.showMessageDialog(this, "Invalid shop selection!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Databaseconn.getConnection()) {
            String query = "INSERT INTO appointments (client_id, provider_id, service_name, " +
                          "appointment_date, appointment_time, status) " +
                          "VALUES (?, ?, ?, ?, ?, 'pending')";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, providerId);
            pstmt.setString(3, selectedService);
            pstmt.setString(4, new SimpleDateFormat("yyyy-MM-dd").format(selectedDate));
            
            String time24 = convertTo24Hour(selectedTime);
            pstmt.setString(5, time24);

            int rowsInserted = pstmt.executeUpdate();

            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Appointment booked successfully!\n\n" +
                    "Service: " + selectedService + "\n" +
                    "Shop: " + selectedShop + "\n" +
                    "Date: " + new SimpleDateFormat("yyyy-MM-dd").format(selectedDate) + "\n" +
                    "Time: " + selectedTime,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearBookingForm();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Booking error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private int extractProviderId(String providerString) {
        try {
            int startIndex = providerString.indexOf("ID: ") + 4;
            int endIndex = providerString.indexOf(")", startIndex);
            return Integer.parseInt(providerString.substring(startIndex, endIndex));
        } catch (Exception e) {
            return -1;
        }
    }

    private void clearBookingForm() {
        serviceCombo.setSelectedIndex(0);
        shopCombo.setSelectedIndex(0);
        dateChooser.setDate(null);
        timeCombo.setSelectedIndex(0);
    }
    
    private String convertTo24Hour(String time12) {
        try {
            SimpleDateFormat displayFormat = new SimpleDateFormat("hh:mm a");
            SimpleDateFormat parseFormat = new SimpleDateFormat("HH:mm:ss");
            java.util.Date date = displayFormat.parse(time12);
            return parseFormat.format(date);
        } catch (Exception e) {
            return "09:00:00";
        }
    }
    
     private JPanel createMyAppointmentsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("My Repair Appointments");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(60, 80, 140));
        title.setBounds(20, 20, 300, 30);
        panel.add(title);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBounds(750, 20, 100, 30);
        refreshButton.setBackground(new Color(70, 120, 200));
        refreshButton.setForeground(Color.WHITE);
        panel.add(refreshButton);

        JPanel appointmentsListPanel = new JPanel();
        appointmentsListPanel.setLayout(new BoxLayout(appointmentsListPanel, BoxLayout.Y_AXIS));
        appointmentsListPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(appointmentsListPanel);
        scrollPane.setBounds(20, 70, 850, 450);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane);

        refreshButton.addActionListener(e -> loadMyAppointments(appointmentsListPanel));
        loadMyAppointments(appointmentsListPanel);

        return panel;
    }

    private void loadMyAppointments(JPanel panel) {
        panel.removeAll();
        
        try (Connection conn = Databaseconn.getConnection()) {
            String query = "SELECT a.*, u.full_name as provider_name, u.phone as provider_phone " +
                          "FROM appointments a " +
                          "JOIN users u ON a.provider_id = u.user_id " +
                          "WHERE a.client_id = ? " +
                          "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                JPanel appointmentCard = createAppointmentCard(
                    rs.getInt("appointment_id"),
                    rs.getString("service_name"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("status"),
                    rs.getString("provider_name"),
                    rs.getString("provider_phone")
                );
                panel.add(appointmentCard);
                panel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            if (panel.getComponentCount() == 0) {
                JLabel noAppointments = new JLabel("No appointments found");
                noAppointments.setFont(new Font("Arial", Font.PLAIN, 16));
                noAppointments.setForeground(Color.GRAY);
                panel.add(noAppointments);
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        panel.revalidate();
        panel.repaint();
    }

    private JPanel createAppointmentCard(int appointmentId, String service, String date, 
                                         String time, String status, String providerName, String providerPhone) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setPreferredSize(new Dimension(820, 100));
        card.setMaximumSize(new Dimension(820, 100));
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
         if ("accepted".equals(status)) {
            card.setBackground(new Color(220, 250, 220));
        } else if ("rejected".equals(status)) {
            card.setBackground(new Color(250, 220, 220));
        } else {
            card.setBackground(new Color(245, 247, 250));
        }

        JLabel serviceLabel = new JLabel("Service: " + service);
        serviceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        serviceLabel.setBounds(15, 10, 400, 20);
        card.add(serviceLabel);

        JLabel dateLabel = new JLabel("Date: " + date + " at " + time);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setBounds(15, 35, 300, 20);
        card.add(dateLabel);

        JLabel providerLabel = new JLabel("Shop: " + providerName + " | " + providerPhone);
        providerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        providerLabel.setForeground(new Color(100, 100, 100));
        providerLabel.setBounds(15, 60, 400, 20);
        card.add(providerLabel);

         JLabel statusLabel = new JLabel();
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setBounds(550, 30, 250, 40);
        statusLabel.setOpaque(true);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        if ("accepted".equals(status)) {
            statusLabel.setText("✓ ACCEPTED");
            statusLabel.setBackground(new Color(72, 187, 120));
            statusLabel.setForeground(Color.WHITE);
        } else if ("rejected".equals(status)) {
            statusLabel.setText("✗ REJECTED");
            statusLabel.setBackground(new Color(245, 101, 101));
            statusLabel.setForeground(Color.WHITE);
        } else {
            statusLabel.setText("⏳ PENDING");
            statusLabel.setBackground(new Color(255, 193, 7));
            statusLabel.setForeground(Color.WHITE);
        }
        
        card.add(statusLabel);

        return card;
    }
}