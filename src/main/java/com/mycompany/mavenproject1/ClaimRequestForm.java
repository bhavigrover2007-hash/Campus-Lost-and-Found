
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ClaimRequestForm extends JFrame {

    private JComboBox<ItemOption> itemBox;
    private JTextArea messageArea;
    private int studentId;

    public ClaimRequestForm(int studentId) {

        this.studentId = studentId;

        setTitle("Claim Request - Campus Lost & Found");
        setSize(550, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("SUBMIT CLAIM REQUEST");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(110, 30, 350, 35);
        panel.add(title);

        JLabel itemLabel = new JLabel("Select Found Item:");
        itemLabel.setBounds(65, 105, 200, 25);
        itemLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(itemLabel);

        itemBox = new JComboBox<>();
        itemBox.setBounds(65, 135, 400, 35);
        panel.add(itemBox);

        JLabel messageLabel = new JLabel("Why are you claiming this item?");
        messageLabel.setBounds(65, 195, 350, 25);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(messageLabel);

        messageArea = new JTextArea();
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(messageArea);
        scroll.setBounds(65, 225, 400, 75);
        panel.add(scroll);

        JButton submit = new JButton("SUBMIT CLAIM");
        submit.setBounds(150, 325, 220, 40);
        submit.setBackground(new Color(35, 75, 125));
        submit.setForeground(Color.WHITE);
        panel.add(submit);

        JButton back = new JButton("BACK");
        back.setBounds(205, 370, 110, 30);
        panel.add(back);

        submit.addActionListener(e -> submitClaim());
        back.addActionListener(e -> dispose());

        add(panel);

        loadFoundItems();
    }

    private void loadFoundItems() {

        String sql = "SELECT item_id, item_name, location "
                + "FROM items WHERE item_type = 'FOUND' "
                + "AND status = 'ACTIVE' AND user_id <> ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    itemBox.addItem(new ItemOption(
                            rs.getInt("item_id"),
                            rs.getString("item_name"),
                            rs.getString("location")
                    ));
                }
            }

            if (itemBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No other student's active found items available.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }

    private void submitClaim() {

        ItemOption selected =
                (ItemOption) itemBox.getSelectedItem();

        String message = messageArea.getText().trim();

        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an item.");
            return;
        }

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please explain why this item belongs to you.");
            return;
        }

        String sql = "INSERT INTO claim_requests "
                + "(item_id, claimant_id, claim_message) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selected.id);
            ps.setInt(2, studentId);
            ps.setString(3, message);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Claim Request Submitted Successfully!");

            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static class ItemOption {

        int id;
        String name;
        String location;

        ItemOption(int id, String name, String location) {
            this.id = id;
            this.name = name;
            this.location = location;
        }

        @Override
        public String toString() {
            return name + " - " + location;
        }
    }
}
