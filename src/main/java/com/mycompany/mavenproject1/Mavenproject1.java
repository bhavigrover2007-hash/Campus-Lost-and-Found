/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject1;

/**
 *
 * @author Dhairya
 */
public class Mavenproject1 {

    public static void main(String[] args) {
      try {
    java.sql.Connection con = DBConnection.getConnection();

    if (con != null) {
        System.out.println("Database Connected Successfully!");
        con.close();
    } else {
        System.out.println("Database Connection Failed!");
    }

} catch (java.sql.SQLException e) {
    e.printStackTrace();
}
    }
}
