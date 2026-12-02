
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class StudentRegisterForm extends JFrame {

    private JTextField nameField, emailField, rollField;
    private JPasswordField passwordField, confirmPasswordField;

    public StudentRegisterForm() {

        setTitle("Student Registration - Campus Lost & Found");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("STUDENT REGISTRATION");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(95, 25, 350, 35);
        panel.add(title);

        addLabel(panel, "Full Name:", 65);
        nameField = addTextField(panel, 65);

        addLabel(panel, "College Email:", 135);
        emailField = addTextField(panel, 135);

        addLabel(panel, "Roll Number:", 205);
        rollField = addTextField(panel, 205);

        addLabel(panel, "Password:", 275);
        passwordField = addPasswordField(panel, 275);

        addLabel(panel, "Confirm Password:", 345);
        confirmPasswordField = addPasswordField(panel, 345);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(125, 420, 240, 40);
        styleButton(registerButton);
        panel.add(registerButton);

        JButton clearButton = new JButton("CLEAR");
        clearButton.setBounds(125, 470, 110, 30);
        panel.add(clearButton);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(255, 470, 110, 30);
        panel.add(backButton);

        registerButton.addActionListener(e -> registerStudent());

        clearButton.addActionListener(e -> clearFields());

        backButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void addLabel(JPanel panel, String text, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBounds(70, y, 150, 25);
        panel.add(label);
    }

    private JTextField addTextField(JPanel panel, int y) {
        JTextField field = new JTextField();
        field.setBounds(70, y + 28, 350, 30);
        panel.add(field);
        return field;
    }

    private JPasswordField addPasswordField(JPanel panel, int y) {
        JPasswordField field = new JPasswordField();
        field.setBounds(70, y + 28, 350, 30);
        panel.add(field);
        return field;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void registerStudent() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String roll = rollField.getText().trim();

        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        if (name.isEmpty() || email.isEmpty() || roll.isEmpty()
                || password.length == 0 || confirmPassword.length == 0) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");
            return;
        }

        if (password.length < 8) {
            JOptionPane.showMessageDialog(this,
                    "Password must contain at least 8 characters.");
            return;
        }

        if (!java.util.Arrays.equals(password, confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.");
            return;
        }

        try {
            String hashedPassword = hashPassword(password);

            String sql = "INSERT INTO users "
                    + "(name, email, password, role, roll_number) "
                    + "VALUES (?, ?, ?, 'STUDENT', ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, hashedPassword);
                ps.setString(4, roll);

                int result = ps.executeUpdate();

                if (result > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Registration Successful!");

                    clearFields();
                    dispose();
                }
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {

            JOptionPane.showMessageDialog(this,
                    "Email or Roll Number already registered.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Registration failed: " + ex.getMessage());
            ex.printStackTrace();

        } finally {
            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirmPassword, '\0');
        }
    }

    private String hashPassword(char[] password) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        int iterations = 120000;

        KeySpec spec = new PBEKeySpec(
                password, salt, iterations, 256);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return iterations + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        rollField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new StudentRegisterForm().setVisible(true));
    }
}
