package com.mycompany.mavenproject1;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

public class ProviderDashboard extends JFrame {
    private int userId;
    private String username;
                 private String fullName;
    private JLabel welcomeLabel;
    private JLabel totalLabel;
    private JLabel pendingLabel;
       private JLabel acceptedLabel;
    private JCheckBox availabilityCheckBox;
                private JPanel availabilityCircle;
 
    
    private JTable appointmentsTable;
                       
               private DefaultTableModel tableModel;

      public ProviderDashboard(int userId, String username, String fullName) {
        this.userId = userId;
    
        
        
        
        this.username = username;
                         this.fullName = fullName;

        setTitle("Repair Shop Dashboard - " + fullName);
               setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
              mainPanel.setBackground(Color.WHITE);

        mainPanel.add(createWelcomePanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
             centerPanel.setBackground(Color.WHITE);
                           centerPanel.add(createStatsAndAvailabilityPanel(), BorderLayout.NORTH);
        centerPanel.add(createAppointmentsPanel(), BorderLayout.CENTER);
  
        mainPanel.add(centerPanel, BorderLayout.CENTER);
       
        
        add(mainPanel);

        loadStatistics();
        loadAppointments();
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(247, 250, 252));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 5, new Color(128, 90, 213)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(new Color(247, 250, 252));

        welcomeLabel = new JLabel("Welcome, " + fullName);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(45, 55, 72));

      
        
        
                          JLabel userIdLabel = new JLabel("ID: " + userId);
        userIdLabel.setFont(new Font("Arial", Font.BOLD, 12));
        userIdLabel.setForeground(Color.WHITE);
        userIdLabel.setBackground(new Color(128, 90, 213));
                          userIdLabel.setOpaque(true);
        userIdLabel.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        leftPanel.add(welcomeLabel);
        leftPanel.add(userIdLabel);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setBackground(new Color(229, 62, 62));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
                               logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logoutButton.addActionListener(e -> {
            dispose();
            new LogInFrame().setVisible(true);
        });

        panel.add(leftPanel, BorderLayout.WEST);
                           panel.add(logoutButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createStatsAndAvailabilityPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

                JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        statsPanel.setBackground(Color.WHITE);

        totalLabel = new JLabel("Total: 0");
        pendingLabel = new JLabel("Pending: 0");
        acceptedLabel = new JLabel("Accepted: 0");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        pendingLabel.setFont(new Font("Arial", Font.BOLD, 14));
        acceptedLabel.setFont(new Font("Arial", Font.BOLD, 14));

        statsPanel.add(totalLabel);
        statsPanel.add(pendingLabel);
        statsPanel.add(acceptedLabel);

        panel.add(statsPanel, BorderLayout.WEST);
        panel.add(createAvailabilityPanel(), BorderLayout.EAST);
        return panel;
    }

    private JPanel createAvailabilityPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("Availability Status");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        availabilityCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int diameter = Math.min(getWidth(), getHeight()) - 20;
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;

                g2d.setColor(availabilityCheckBox != null && availabilityCheckBox.isSelected() 
                            ? new Color(72, 187, 120) : new Color(245, 101, 101));
                g2d.fillOval(x, y, diameter, diameter);

                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                String text = availabilityCheckBox != null && availabilityCheckBox.isSelected() 
                             ? "AVAILABLE" : "NOT AVAILABLE";
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, 
                            (getHeight() + fm.getAscent()) / 2);
            }
        };

        availabilityCircle.setPreferredSize(new Dimension(120, 120));
        availabilityCircle.setMaximumSize(new Dimension(120, 120));
        availabilityCircle.setAlignmentX(Component.CENTER_ALIGNMENT);
        availabilityCircle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        availabilityCircle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (availabilityCheckBox != null) {
                    availabilityCheckBox.setSelected(!availabilityCheckBox.isSelected());
                    availabilityCircle.repaint();
                }
            }
        });
        
        panel.add(availabilityCircle);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        availabilityCheckBox = new JCheckBox("I am available for appointments");
        availabilityCheckBox.setFont(new Font("Arial", Font.PLAIN, 13));
        availabilityCheckBox.setSelected(true);
        availabilityCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        availabilityCheckBox.setBackground(Color.WHITE);
        availabilityCheckBox.setFocusPainted(false);
        availabilityCheckBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        availabilityCheckBox.addActionListener(e -> availabilityCircle.repaint());
        panel.add(availabilityCheckBox);

        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("My Appointments");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(45, 55, 72));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Client Name", "Contact", "Service", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentsTable = new JTable(tableModel);
        appointmentsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        appointmentsTable.setRowHeight(40);
        appointmentsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        appointmentsTable.getTableHeader().setBackground(new Color(74, 85, 104));
        appointmentsTable.getTableHeader().setForeground(Color.WHITE);
  
        
        
      JScrollPane scrollPane = new JScrollPane(appointmentsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 2));
                        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionPanel.setBackground(Color.WHITE);
 
        
        
                      JButton rejectBtn = new JButton("Reject");
        styleButton(rejectBtn, new Color(245, 101, 101));
    rejectBtn.addActionListener(e -> handleStatusUpdate("rejected"));

        JButton acceptBtn = new JButton("Accept");
                      styleButton(acceptBtn, new Color(72, 187, 120));
        acceptBtn.addActionListener(e -> handleStatusUpdate("accepted"));

    
        
        
        actionPanel.add(rejectBtn);
                 actionPanel.add(acceptBtn);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void styleButton(JButton button, Color bg) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
                 
        
        button.setBackground(bg);
        button.setFocusPainted(false);
                    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
    }

    private void handleStatusUpdate(String newStatus) {
        int selectedRow = appointmentsTable.getSelectedRow();
                  
                      if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.");
            return;
        }

        int appointmentId = (int) tableModel.getValueAt(selectedRow, 0);
                          String currentStatus = (String) tableModel.getValueAt(selectedRow, 6);

        if (!currentStatus.equalsIgnoreCase("pending")) {
                        JOptionPane.showMessageDialog(this, "Only pending appointments can be updated.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Confirm " + newStatus + "?", "Update Status", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Databaseconn.getConnection()) {
          String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                               pstmt.setString(1, newStatus);
                pstmt.setInt(2, appointmentId);
                
                if (pstmt.executeUpdate() > 0) {
                    loadStatistics();
                    loadAppointments();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        
        
        
    }

    private void loadStatistics() {
        try (Connection conn = Databaseconn.getConnection()) {
                            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT COUNT(*) as total FROM appointments WHERE provider_id = ?");
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
        
            
            
            
            
                               if (rs.next()) totalLabel.setText("Total: " + rs.getInt("total"));

            pstmt = conn.prepareStatement(
                "SELECT COUNT(*) as pending FROM appointments WHERE provider_id = ? AND status='pending'");
            pstmt.setInt(1, userId);
                                  rs = pstmt.executeQuery();
            if (rs.next()) pendingLabel.setText("Pending: " + rs.getInt("pending"));

            pstmt = conn.prepareStatement(
                "SELECT COUNT(*) as accepted FROM appointments WHERE provider_id = ? AND status='accepted'");
                                     pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
        
            
            
            if (rs.next()) acceptedLabel.setText("Accepted: " + rs.getInt("accepted"));

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadAppointments() {
        try (Connection conn = Databaseconn.getConnection()) {
            String query = "SELECT a.appointment_id, u.full_name, u.email, u.phone, " +
                "a.service_name, a.appointment_date, a.appointment_time, a.status " +
                             "FROM appointments a JOIN users u ON a.client_id = u.user_id " +
                "WHERE a.provider_id = ? ORDER BY a.appointment_date, a.appointment_time";

            PreparedStatement pstmt = conn.prepareStatement(query);
                             
                       pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            tableModel.setRowCount(0);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("appointment_id"),
                    rs.getString("full_name"),
                                      rs.getString("email") + " / " + rs.getString("phone"),
                    rs.getString("service_name"),
                    rs.getString("appointment_date"),
                                        
                    
                                rs.getString("appointment_time"),
                    rs.getString("status")
                              };
                tableModel.addRow(row);
                          }
        } catch (SQLException ex) {
                                    ex.printStackTrace();
        }
    }
}