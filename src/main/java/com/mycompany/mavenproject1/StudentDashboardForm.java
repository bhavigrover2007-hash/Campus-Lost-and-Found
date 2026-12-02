
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;

public class StudentDashboardForm extends JFrame {

    private int studentId;
    private String studentName;

    public StudentDashboardForm(int studentId, String studentName) {

        this.studentId = studentId;
        this.studentName = studentName;

        setTitle("Campus Lost & Found - Student Dashboard");
        setSize(750, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("STUDENT DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(30, 60, 100));
        title.setBounds(190, 25, 400, 40);
        panel.add(title);

        JLabel welcome = new JLabel("Welcome, " + studentName + "!");
        welcome.setFont(new Font("Arial", Font.BOLD, 18));
        welcome.setBounds(250, 75, 350, 30);
        panel.add(welcome);

        JLabel subtitle = new JLabel("Find what is lost. Return what is found.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setBounds(230, 110, 350, 25);
        panel.add(subtitle);

        JButton searchButton = createButton("SEARCH ITEMS", 155);
        JButton lostButton = createButton("REPORT LOST ITEM", 210);
        JButton foundButton = createButton("REPORT FOUND ITEM", 265);
        JButton reportsButton = createButton("MY REPORTS", 320);
        JButton claimButton = createButton("CLAIM FOUND ITEM", 375);
        JButton myClaimsButton = createButton("MY CLAIMS", 430);
        JButton notificationButton = createButton("MY NOTIFICATIONS", 485);
        JButton profileButton = createButton("MY PROFILE", 485);
        JButton logoutButton = createButton("LOGOUT", 540);

        panel.add(searchButton);
        panel.add(lostButton);
        panel.add(foundButton);
        panel.add(reportsButton);
        panel.add(claimButton);
        panel.add(myClaimsButton);
        panel.add(notificationButton);
        panel.add(profileButton);
        panel.add(logoutButton);

        searchButton.addActionListener(e ->
            new SearchForm().setVisible(true)
        );

        lostButton.addActionListener(e ->
            new ReportLostItemForm(studentId).setVisible(true)
        );

        foundButton.addActionListener(e ->
            new ReportFoundItemForm(studentId).setVisible(true)
        );

        reportsButton.addActionListener(e ->
            new MyReportsForm(studentId).setVisible(true)
        );

        claimButton.addActionListener(e ->
            new ClaimRequestForm(studentId).setVisible(true)
        );

        myClaimsButton.addActionListener(e ->
            new MyClaimsForm(studentId).setVisible(true)
        );
        
        notificationButton.addActionListener(e ->
    new MyNotificationsForm(studentId).setVisible(true)
);

        profileButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                "Student ID: " + studentId
                + "\nName: " + studentName)
        );

        logoutButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });

        add(panel);
    }

    private JButton createButton(String text, int y) {

        JButton button = new JButton(text);
        button.setBounds(180, y, 390, 45);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(new Color(35, 75, 125));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }
}