package test;

import database.DBConnection;
import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("==================================");
            System.out.println(" SmartPark EDU Database Connected ");
            System.out.println("==================================");

            try {
                con.close();
                System.out.println("Connection Closed Successfully.");
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            System.out.println("Database Connection Failed!");
        }
    }
}