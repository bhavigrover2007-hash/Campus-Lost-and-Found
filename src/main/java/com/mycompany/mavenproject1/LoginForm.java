
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    public LoginForm() {

        setTitle("Campus Lost & Found - Login Portal");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(240, 245, 250));
        mainPanel.setLayout(null);

        JLabel title = new JLabel("CAMPUS LOST & FOUND");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(95, 45, 380, 40);
        mainPanel.add(title);

        JLabel subtitle = new JLabel("Welcome! Choose your portal");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setBounds(155, 100, 300, 30);
        mainPanel.add(subtitle);

        JButton studentLogin = new JButton("STUDENT LOGIN");
        studentLogin.setBounds(150, 160, 250, 40);
        styleButton(studentLogin);
        mainPanel.add(studentLogin);

        JButton register = new JButton("STUDENT REGISTRATION");
        register.setBounds(150, 220, 250, 40);
        styleButton(register);
        mainPanel.add(register);

        JButton adminLogin = new JButton("ADMIN LOGIN");
        adminLogin.setBounds(150, 280, 250, 40);
        styleButton(adminLogin);
        mainPanel.add(adminLogin);

        JLabel footer = new JLabel("Smart Campus Item Recovery System");
        footer.setFont(new Font("Arial", Font.ITALIC, 12));
        footer.setBounds(155, 355, 300, 25);
        mainPanel.add(footer);

       studentLogin.addActionListener(e -> {
    new StudentLoginForm().setVisible(true);
});

        register.addActionListener(e -> {
    new StudentRegisterForm().setVisible(true);
});

        adminLogin.addActionListener(e -> {
    new AdminLoginForm().setVisible(true);
});
        add(mainPanel);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
