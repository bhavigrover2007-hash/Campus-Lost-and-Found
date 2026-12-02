
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardForm extends JFrame {

    private int adminId;
    private String adminName;

    public AdminDashboardForm(int adminId, String adminName) {

        this.adminId = adminId;
        this.adminName = adminName;

        setTitle("Campus Lost & Found - Admin Dashboard");
        setSize(750, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("ADMIN DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(200, 35, 400, 40);
        panel.add(title);

        JLabel welcome = new JLabel("Welcome Admin, " + adminName);
        welcome.setFont(new Font("Arial", Font.BOLD, 18));
        welcome.setBounds(220, 95, 400, 30);
        panel.add(welcome);

        JButton studentsButton =
                createButton("VIEW ALL STUDENTS", 165);

        JButton itemsButton =
                createButton("VIEW ALL LOST & FOUND ITEMS", 235);

        JButton manageButton =
                createButton("MANAGE ITEMS", 305);
        
        JButton claimsButton =
        createButton("VIEW CLAIM REQUESTS", 375);

        JButton logoutButton =
                createButton("LOGOUT", 445);

        panel.add(studentsButton);
        panel.add(itemsButton);
        panel.add(manageButton);
        panel.add(claimsButton);
        panel.add(logoutButton);

        studentsButton.addActionListener(e -> viewStudents());

        itemsButton.addActionListener(e ->
                new ViewItemsForm().setVisible(true));

        manageButton.addActionListener(e ->
                new ViewItemsForm().setVisible(true));
        
        claimsButton.addActionListener(e -> {
    new AdminClaimsForm().setVisible(true);
});

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });

        add(panel);
    }

    private JButton createButton(String text, int y) {

        JButton button = new JButton(text);
        button.setBounds(160, y, 430, 50);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void viewStudents() {

        JFrame frame = new JFrame("All Registered Students");
        frame.setSize(750, 400);
        frame.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "User ID", "Name", "Email", "Roll Number", "Role"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);

        String sql = "SELECT user_id, name, email, "
                + "roll_number, role FROM users ORDER BY user_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("roll_number"),
                    rs.getString("role")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
            return;
        }

        frame.add(new JScrollPane(table));
        frame.setVisible(true);
    }
}
