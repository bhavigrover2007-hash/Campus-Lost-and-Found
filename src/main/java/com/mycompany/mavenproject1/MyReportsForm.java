
package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MyReportsForm extends JFrame {

    private JTable reportsTable;
    private DefaultTableModel model;
    private int studentId;

    public MyReportsForm(int studentId) {

        this.studentId = studentId;

        setTitle("My Reports - Campus Lost & Found");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("MY LOST & FOUND REPORTS",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 60, 100));
        mainPanel.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{
                    "Item ID", "Item Name", "Category",
                    "Description", "Location", "Date",
                    "Type", "Status"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportsTable = new JTable(model);
        reportsTable.setRowHeight(28);
        reportsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        reportsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(reportsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        styleButton(refreshButton);
        styleButton(closeButton);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadReports());
        closeButton.addActionListener(e -> dispose());

        add(mainPanel);

        loadReports();
    }

    private void loadReports() {

        model.setRowCount(0);

        String sql = "SELECT item_id, item_name, category, "
                + "description, location, item_date, "
                + "item_type, status "
                + "FROM items WHERE user_id = ? "
                + "ORDER BY item_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getDate("item_date"),
                        rs.getString("item_type"),
                        rs.getString("status")
                    });
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "You have not submitted any reports yet.");
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
