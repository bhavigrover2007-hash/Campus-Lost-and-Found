
package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;

public class ItemDAO {

    public boolean addItem(String name, String category,
            String description, String location,
            String date, String type, String status) {

        String sql = "INSERT INTO items "
                + "(item_name, category, description, location, "
                + "item_date, item_type, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, description);
            ps.setString(4, location);
            ps.setDate(5, Date.valueOf(date));
            ps.setString(6, type);
            ps.setString(7, status.trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }
}
