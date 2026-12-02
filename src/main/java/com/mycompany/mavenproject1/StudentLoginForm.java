
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class StudentLoginForm extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public StudentLoginForm() {

        setTitle("Student Login - Campus Lost & Found");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("STUDENT LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(140, 40, 280, 40);
        panel.add(title);

        JLabel emailLabel = new JLabel("College Email:");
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

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(145, 295, 210, 40);
        styleButton(loginButton);
        panel.add(loginButton);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(190, 345, 120, 30);
        panel.add(backButton);

        loginButton.addActionListener(e -> loginStudent());

        backButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loginStudent() {

        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();

        if (email.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please enter email and password.");
            Arrays.fill(password, '\0');
            return;
        }

        String sql = "SELECT user_id, name, password FROM users "
                   + "WHERE email = ? AND role = 'STUDENT'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password");

                    if (verifyPassword(password, storedHash)) {

                        String studentName = rs.getString("name");
                        int studentId = rs.getInt("user_id");

                        JOptionPane.showMessageDialog(this,
                                "Welcome, " + studentName + "!");

                        passwordField.setText("");
                        dispose();

                        // Open existing dashboard
                        StudentDashboardForm dashboard =
        new StudentDashboardForm(studentId, studentName);

dashboard.setVisible(true);

                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Invalid email or password.");
                    }

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid email or password.");
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Login error: " + ex.getMessage());
            ex.printStackTrace();

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private boolean verifyPassword(char[] password,
                                   String storedHash) throws Exception {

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
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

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
                new StudentLoginForm().setVisible(true));
    }
}

