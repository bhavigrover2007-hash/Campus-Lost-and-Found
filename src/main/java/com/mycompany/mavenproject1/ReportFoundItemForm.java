
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ReportFoundItemForm extends JFrame {

    private JTextField nameField, locationField, dateField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;

    private int studentId;

    public ReportFoundItemForm(int studentId) {

        this.studentId = studentId;

        setTitle("Report Found Item");
        setSize(550, 570);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("REPORT FOUND ITEM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(135, 25, 320, 35);
        panel.add(title);

        addLabel(panel, "Item Name:", 85);
        nameField = addTextField(panel, 85);

        addLabel(panel, "Category:", 145);

        categoryBox = new JComboBox<>(new String[]{
            "Select Category", "Electronics", "Books",
            "Bags", "Clothing", "ID Card",
            "Keys", "Wallet", "Other"
        });

        categoryBox.setBounds(70, 173, 390, 32);
        panel.add(categoryBox);

        addLabel(panel, "Description:", 215);

        descriptionArea = new JTextArea();
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(descriptionArea);
        scroll.setBounds(70, 243, 390, 65);
        panel.add(scroll);

        addLabel(panel, "Found Location:", 315);
        locationField = addTextField(panel, 315);

        addLabel(panel, "Found Date (YYYY-MM-DD):", 375);
        dateField = addTextField(panel, 375);
        dateField.setText(LocalDate.now().toString());

        JButton submitButton = new JButton("SUBMIT REPORT");
        submitButton.setBounds(145, 450, 240, 40);
        styleButton(submitButton);
        panel.add(submitButton);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(205, 505, 120, 30);
        panel.add(backButton);

        submitButton.addActionListener(e -> submitReport());
        backButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void addLabel(JPanel panel, String text, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBounds(70, y, 300, 25);
        panel.add(label);
    }

    private JTextField addTextField(JPanel panel, int y) {
        JTextField field = new JTextField();
        field.setBounds(70, y + 28, 390, 32);
        panel.add(field);
        return field;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    private void submitReport() {

        String name = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String description = descriptionArea.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();

        if (name.isEmpty() || category.equals("Select Category")
                || location.isEmpty() || date.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields.");
            return;
        }

        try {
            Date.valueOf(date);

            String sql = "INSERT INTO items "
                    + "(item_name, category, description, location, "
                    + "item_date, item_type, status, user_id) "
                    + "VALUES (?, ?, ?, ?, ?, 'FOUND', 'ACTIVE', ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, category);
                ps.setString(3, description);
                ps.setString(4, location);
                ps.setDate(5, Date.valueOf(date));
                ps.setInt(6, studentId);

                if (ps.executeUpdate() > 0) {

                    JOptionPane.showMessageDialog(this,
                            "Found Item Report Submitted Successfully!");

                    dispose();
                }
            }

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    "Please enter date in YYYY-MM-DD format.");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
