
package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MyClaimsForm extends JFrame {

    private int studentId;
    private JTable table;
    private DefaultTableModel model;

    public MyClaimsForm(int studentId) {

        this.studentId = studentId;

        setTitle("My Claim Requests");
        setSize(950, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("MY CLAIM REQUESTS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 60, 100));
        panel.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Claim ID", "Item ID", "Item Name",
                "Location", "Message", "Status", "Date"}, 0
        );

        table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadClaims());
        closeButton.addActionListener(e -> dispose());

        add(panel);

        loadClaims();
    }

    private void loadClaims() {

        model.setRowCount(0);

        String sql = "SELECT c.claim_id, c.item_id, i.item_name, "
                + "i.location, c.claim_message, c.claim_status, "
                + "c.claim_date "
                + "FROM claim_requests c "
                + "JOIN items i ON c.item_id = i.item_id "
                + "WHERE c.claimant_id = ? "
                + "ORDER BY c.claim_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("claim_id"),
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getString("location"),
                    rs.getString("claim_message"),
                    rs.getString("claim_status"),
                    rs.getTimestamp("claim_date")
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "You have not submitted any claim requests yet.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading claims: " + e.getMessage());
        }
    }
}
