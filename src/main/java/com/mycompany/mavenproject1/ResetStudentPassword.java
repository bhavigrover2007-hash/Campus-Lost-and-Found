
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class ResetStudentPassword {

    private static String hashPassword(char[] password)
            throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        int iterations = 120000;

        KeySpec spec = new PBEKeySpec(
                password, salt, iterations, 256);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return iterations + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static void main(String[] args) {

        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmField = new JPasswordField(20);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Student Email:"));
        panel.add(emailField);

        panel.add(new JLabel("New Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Confirm New Password:"));
        panel.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
                null, panel,
                "Reset Student Password",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();

        try {
            if (email.isEmpty() || password.length < 8) {
                JOptionPane.showMessageDialog(null,
                        "Enter email and password of at least 8 characters.");
                return;
            }

            if (!Arrays.equals(password, confirm)) {
                JOptionPane.showMessageDialog(null,
                        "Passwords do not match.");
                return;
            }

            String hashedPassword = hashPassword(password);

            String sql =
                    "UPDATE users SET password = ? "
                    + "WHERE email = ? AND role = 'STUDENT'";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, hashedPassword);
                ps.setString(2, email);

                int updated = ps.executeUpdate();

                if (updated > 0) {
                    JOptionPane.showMessageDialog(null,
                            "Password reset successful!");
                } else {
                    JOptionPane.showMessageDialog(null,
                            "Student account not found. Check the email.");
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Error: " + ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }
}
