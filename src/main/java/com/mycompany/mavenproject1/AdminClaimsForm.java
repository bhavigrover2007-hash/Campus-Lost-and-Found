
package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminClaimsForm extends JFrame {

    private JTable claimsTable;
    private DefaultTableModel model;

    public AdminClaimsForm() {

        setTitle("Admin - Manage Claim Requests");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel(
                "MANAGE CLAIM REQUESTS",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 60, 100));
        panel.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{
                    "Claim ID", "Item ID", "Item Name",
                    "Location", "Claimant", "Email",
                    "Message", "Status", "Date"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        claimsTable = new JTable(model);
        claimsTable.setRowHeight(28);
        claimsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {65, 60, 120, 110, 120, 170, 220, 100, 130};

        for (int i = 0; i < widths.length; i++) {
            claimsTable.getColumnModel()
                    .getColumn(i).setPreferredWidth(widths[i]);
        }

        claimsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        panel.add(new JScrollPane(claimsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton approveButton = new JButton("APPROVE");
        JButton rejectButton = new JButton("REJECT");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        styleButton(approveButton);
        styleButton(rejectButton);
        styleButton(refreshButton);
        styleButton(closeButton);

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        approveButton.addActionListener(e -> updateClaim("APPROVED"));
        rejectButton.addActionListener(e -> updateClaim("REJECTED"));
        refreshButton.addActionListener(e -> loadClaims());
        closeButton.addActionListener(e -> dispose());

        add(panel);

        loadClaims();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadClaims() {

        model.setRowCount(0);

        String sql =
                "SELECT c.claim_id, i.item_id, i.item_name, "
                + "i.location, u.name, u.email, c.claim_message, "
                + "c.claim_status, c.claim_date "
                + "FROM claim_requests c "
                + "JOIN items i ON c.item_id = i.item_id "
                + "JOIN users u ON c.claimant_id = u.user_id "
                + "ORDER BY c.claim_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("claim_id"),
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getString("location"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("claim_message"),
                    rs.getString("claim_status"),
                    rs.getTimestamp("claim_date")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }

    private void sendNotification(
            Connection con, int userId, String message
    ) throws SQLException {

        String sql =
                "INSERT INTO notifications (user_id, message) "
                + "VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.executeUpdate();
        }
    }

    private void updateClaim(String newStatus) {

        int selectedRow = claimsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a claim request first.");
            return;
        }

        int claimId = ((Number) model.getValueAt(selectedRow, 0)).intValue();
        int itemId = ((Number) model.getValueAt(selectedRow, 1)).intValue();

        String itemName = model.getValueAt(selectedRow, 2).toString();
        String currentStatus = model.getValueAt(selectedRow, 7).toString();

        if (!currentStatus.equals("PENDING")) {
            JOptionPane.showMessageDialog(this,
                    "This claim has already been processed.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + newStatus
                + " this claim?",
                "Confirm Action",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String claimantSQL =
                "SELECT claimant_id FROM claim_requests "
                + "WHERE claim_id = ? AND claim_status = 'PENDING'";

        String claimSQL =
                "UPDATE claim_requests SET claim_status = ? "
                + "WHERE claim_id = ? AND claim_status = 'PENDING'";

        String itemSQL =
                "UPDATE items SET status = 'CLAIMED' "
                + "WHERE item_id = ? AND item_type = 'FOUND' "
                + "AND status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int claimantId;

                try (PreparedStatement ps =
                        con.prepareStatement(claimantSQL)) {

                    ps.setInt(1, claimId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "This claim is no longer pending.");
                        }

                        claimantId = rs.getInt("claimant_id");
                    }
                }

                if (newStatus.equals("APPROVED")) {

                    try (PreparedStatement ps =
                            con.prepareStatement(itemSQL)) {

                        ps.setInt(1, itemId);

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "Item is no longer available.");
                        }
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(claimSQL)) {

                    ps.setString(1, newStatus);
                    ps.setInt(2, claimId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Claim could not be updated.");
                    }
                }

                if (newStatus.equals("APPROVED")) {

                    sendNotification(
                            con,
                            claimantId,
                            "Your claim for " + itemName
                            + " has been APPROVED."
                    );

                    String otherClaimsSQL =
                            "SELECT claim_id, claimant_id "
                            + "FROM claim_requests "
                            + "WHERE item_id = ? AND claim_id <> ? "
                            + "AND claim_status = 'PENDING'";

                    try (PreparedStatement ps =
                            con.prepareStatement(otherClaimsSQL)) {

                        ps.setInt(1, itemId);
                        ps.setInt(2, claimId);

                        try (ResultSet rs = ps.executeQuery()) {

                            while (rs.next()) {

                                int otherClaimId =
                                        rs.getInt("claim_id");

                                int otherUserId =
                                        rs.getInt("claimant_id");

                                try (PreparedStatement update =
                                        con.prepareStatement(
                                            "UPDATE claim_requests "
                                            + "SET claim_status = 'REJECTED' "
                                            + "WHERE claim_id = ? "
                                            + "AND claim_status = 'PENDING'"
                                        )) {

                                    update.setInt(1, otherClaimId);
                                    update.executeUpdate();
                                }

                                sendNotification(
                                        con,
                                        otherUserId,
                                        "Your claim for " + itemName
                                        + " was REJECTED because another "
                                        + "claim was approved."
                                );
                            }
                        }
                    }

                } else {

                    sendNotification(
                            con,
                            claimantId,
                            "Your claim for " + itemName
                            + " has been REJECTED."
                    );
                }

                con.commit();

                JOptionPane.showMessageDialog(this,
                        "Claim " + newStatus
                        + " Successfully!\nNotification sent to student.");

                loadClaims();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to update claim: " + ex.getMessage());

            ex.printStackTrace();
        }
    }
}
