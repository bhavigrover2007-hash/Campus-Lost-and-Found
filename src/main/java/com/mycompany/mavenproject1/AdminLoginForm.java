
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AdminLoginForm extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public AdminLoginForm() {

        setTitle("Admin Login - Campus Lost & Found");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("ADMIN LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(150, 40, 250, 40);
        panel.add(title);

        JLabel emailLabel = new JLabel("Admin Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 15));
        emailLabel.setBounds(75, 115, 150, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(75, 145, 340, 35);
        panel.add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 15));
        passwordLabel.setBounds(75, 200, 150, 25);
        panel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(75, 230, 340, 35);
        panel.add(passwordField);

        JButton loginButton = new JButton("ADMIN LOGIN");
        loginButton.setBounds(125, 295, 250, 40);
        styleButton(loginButton);
        panel.add(loginButton);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(190, 345, 120, 30);
        panel.add(backButton);

        loginButton.addActionListener(e -> adminLogin());
        backButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
    }

    private void adminLogin() {

        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();

        if (email.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please enter email and password.");
            java.util.Arrays.fill(password, '\0');
            return;
        }

        String sql = "SELECT user_id, name, password FROM users "
                   + "WHERE email = ? AND role = 'ADMIN'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password");

                    if (verifyPassword(password, storedHash)) {

                        int adminId = rs.getInt("user_id");
                        String adminName = rs.getString("name");

                        JOptionPane.showMessageDialog(this,
                                "Welcome Admin, " + adminName + "!");

                        passwordField.setText("");
                        dispose();

                        // Admin dashboard will be connected next.
                        AdminDashboardForm dashboard =
        new AdminDashboardForm(adminId, adminName);

dashboard.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Invalid admin email or password.");
                    }

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Admin account not found.");
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Login Error: " + ex.getMessage());
            ex.printStackTrace();

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    private boolean verifyPassword(char[] password,
                                   String storedHash) throws Exception {

        if (storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        if (iterations < 1 || iterations > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, iterations, expectedHash.length * 8);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return java.security.MessageDigest.isEqual(
                    expectedHash, actualHash);

        } finally {
            spec.clearPassword();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AdminLoginForm().setVisible(true));
    }
}
