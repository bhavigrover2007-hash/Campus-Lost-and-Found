
package com.mycompany.mavenproject1;

import javax.swing.*;
import java.awt.*;

public class DashboardForm extends JFrame {

    public DashboardForm() {

        setTitle("Campus Lost & Found System");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel title = new JLabel("CAMPUS LOST & FOUND");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setHorizontalAlignment(JLabel.CENTER);

        JLabel subtitle = new JLabel(
                "Find what is lost. Return what is found.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setHorizontalAlignment(JLabel.CENTER);

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.add(title);
        headingPanel.add(subtitle);

        JButton btnAdd = new JButton("ADD LOST / FOUND ITEM");
        JButton btnView = new JButton("VIEW & MANAGE ITEMS");
        JButton btnSearch = new JButton("SEARCH ITEMS");
        JButton btnExit = new JButton("EXIT");

        Font buttonFont = new Font("Arial", Font.BOLD, 17);

        JButton[] buttons = {
            btnAdd, btnView, btnSearch, btnExit
        };

        for (JButton button : buttons) {
            button.setFont(buttonFont);
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(350, 55));
        }

        JPanel buttonPanel = new JPanel(
                new GridLayout(4, 1, 15, 15));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnExit);

        btnAdd.addActionListener(e -> {
            new AddItemForm().setVisible(true);
        });

        btnView.addActionListener(e -> {
            new ViewItemsForm().setVisible(true);
        });

        btnSearch.addActionListener(e -> {
            new SearchForm().setVisible(true);
        });

        btnExit.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        mainPanel.add(headingPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new DashboardForm().setVisible(true));
    }
}
