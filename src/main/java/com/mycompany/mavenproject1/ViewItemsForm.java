
package com.mycompany.mavenproject1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class ViewItemsForm extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilter;

    public ViewItemsForm() {
        setTitle("Campus Lost & Found - Manage Items");
        setSize(1100, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("MANAGE LOST & FOUND ITEMS");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setHorizontalAlignment(JLabel.CENTER);

        String[] columns = {
            "ID", "Item Name", "Category", "Description",
            "Location", "Date", "Type", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        txtSearch = new JTextField(15);
        cmbFilter = new JComboBox<>(new String[]{"ALL", "LOST", "FOUND"});

        JButton btnSearch = new JButton("SEARCH");
        JButton btnRefresh = new JButton("REFRESH");
        JButton btnUpdate = new JButton("UPDATE ITEM");
        JButton btnDelete = new JButton("DELETE ITEM");
        JButton btnClose = new JButton("CLOSE");

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search Item:"));
        searchPanel.add(txtSearch);
        searchPanel.add(cmbFilter);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClose);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> searchItems());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilter.setSelectedIndex(0);
            loadItems();
        });
        btnUpdate.addActionListener(e -> updateItem());
        btnDelete.addActionListener(e -> deleteItem());
        btnClose.addActionListener(e -> dispose());

        loadItems();
    }

    private void loadItems() {
        model.setRowCount(0);

        String sql = "SELECT * FROM items ORDER BY item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getString("location"),
                    rs.getDate("item_date"),
                    rs.getString("item_type"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void searchItems() {
        model.setRowCount(0);

        String sql = "SELECT * FROM items WHERE item_name LIKE ? "
                + "AND (? = 'ALL' OR item_type = ?) ORDER BY item_id";

        String search = txtSearch.getText().trim();
        String filter = cmbFilter.getSelectedItem().toString();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + search + "%");
            ps.setString(2, filter);
            ps.setString(3, filter);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getDate("item_date"),
                        rs.getString("item_type"),
                        rs.getString("status")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateItem() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField name = new JTextField(model.getValueAt(row, 1).toString());
        JComboBox<String> category = new JComboBox<>(new String[]{
            "Books", "Electronics", "Bags", "Documents",
            "Clothing", "Accessories", "Other"
        });
        category.setSelectedItem(model.getValueAt(row, 2).toString());

        JTextField description = new JTextField(model.getValueAt(row, 3).toString());
        JTextField location = new JTextField(model.getValueAt(row, 4).toString());
        JTextField date = new JTextField(model.getValueAt(row, 5).toString());

        JComboBox<String> type = new JComboBox<>(new String[]{"LOST", "FOUND"});
        type.setSelectedItem(model.getValueAt(row, 6).toString());

        JComboBox<String> status = new JComboBox<>(
                new String[]{"ACTIVE", "PENDING", "CLAIMED"});
        status.setSelectedItem(model.getValueAt(row, 7).toString());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Item Name:"));
        panel.add(name);
        panel.add(new JLabel("Category:"));
        panel.add(category);
        panel.add(new JLabel("Description:"));
        panel.add(description);
        panel.add(new JLabel("Location:"));
        panel.add(location);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(date);
        panel.add(new JLabel("Type:"));
        panel.add(type);
        panel.add(new JLabel("Status:"));
        panel.add(status);

        int choice = JOptionPane.showConfirmDialog(
                this, panel, "Update Item",
                JOptionPane.OK_CANCEL_OPTION);

        if (choice != JOptionPane.OK_OPTION) return;

        if (name.getText().trim().isEmpty()
                || location.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and location are required!");
            return;
        }

        try {
            LocalDate.parse(date.getText().trim());

            String sql = "UPDATE items SET item_name=?, category=?, "
                    + "description=?, location=?, item_date=?, "
                    + "item_type=?, status=? WHERE item_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name.getText().trim());
                ps.setString(2, category.getSelectedItem().toString());
                ps.setString(3, description.getText().trim());
                ps.setString(4, location.getText().trim());
                ps.setDate(5, Date.valueOf(date.getText().trim()));
                ps.setString(6, type.getSelectedItem().toString());
                ps.setString(7, status.getSelectedItem().toString());
                ps.setInt(8, id);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Item updated successfully!");
                loadItems();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Enter date as YYYY-MM-DD!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteItem() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int choice = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to delete this item?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM items WHERE item_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Item deleted successfully!");
            loadItems();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new ViewItemsForm().setVisible(true));
    }
}
