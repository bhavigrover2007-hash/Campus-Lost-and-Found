
package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MyNotificationsForm extends JFrame {

    private int studentId;
    private JTable table;
    private DefaultTableModel model;

    public MyNotificationsForm(int studentId) {

        this.studentId = studentId;

        setTitle("My Notifications");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(240, 245, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                "MY NOTIFICATIONS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(30, 60, 100));

        panel.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{
                    "Notification ID",
                    "Message",
                    "Status",
                    "Date"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton readButton = new JButton("MARK AS READ");
        JButton refreshButton = new JButton("REFRESH");
        JButton closeButton = new JButton("CLOSE");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(readButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        readButton.addActionListener(e -> markAsRead());
        refreshButton.addActionListener(e -> loadNotifications());
        closeButton.addActionListener(e -> dispose());

        add(panel);

        loadNotifications();
    }

    private void loadNotifications() {

        model.setRowCount(0);

        String sql =
                "SELECT notification_id, message, is_read, created_at "
                + "FROM notifications WHERE user_id = ? "
                + "ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String status = rs.getBoolean("is_read")
                            ? "READ" : "UNREAD";

                    model.addRow(new Object[]{
                        rs.getInt("notification_id"),
                        rs.getString("message"),
                        status,
                        rs.getTimestamp("created_at")
                    });
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Error loading notifications: " + ex.getMessage());
        }
    }

    private void markAsRead() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a notification first.");
            return;
        }

        int notificationId =
                ((Number) model.getValueAt(row, 0)).intValue();

        String sql =
                "UPDATE notifications SET is_read = TRUE "
                + "WHERE notification_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.setInt(2, studentId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Notification marked as read!");

            loadNotifications();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }
}
