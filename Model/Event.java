// Event.java - Handles event operations
package Ticket_Booking_System.Model;

import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.sql.*;
import java.util.Scanner;

public class Event {

    public static void viewEvents(DatabaseConnector dc) throws SQLException {
        System.out.println("\n=== Available Events ===");
        String query = "SELECT * FROM events";
        ResultSet rs = dc.executeQuery(query);

        System.out.println("+------------+----------------------+-------------+---------------------+---------------------+--------------+----------------+");
        System.out.println("| Event ID   | Event Name           | Type        | Location            | Event Date          | Event Time   | Available Seats|");
        System.out.println("+------------+----------------------+-------------+---------------------+---------------------+--------------+----------------+");

        while (rs.next()) {
            System.out.printf("| %-10s | %-20s | %-11s | %-19s | %-19s | %-12s | %-14s |\n",
                    rs.getInt("event_id"),
                    rs.getString("event_name"),
                    rs.getString("event_type"),
                    rs.getString("location"),
                    rs.getDate("event_date"),
                    rs.getTime("event_time"),
                    rs.getInt("available_seats"));
        }
        System.out.println("+------------+----------------------+-------------+---------------------+---------------------+--------------+----------------+");
    }

    public static void addEvent(Scanner sc, DatabaseConnector dc) throws SQLException {
        System.out.println("\n=== Add New Event ===");
        System.out.print("Enter event name: ");
        String eventName = sc.nextLine();
        String eventType;
        while (true) {
            System.out.print("Enter event type (concert/sports/music/festival): ");
            eventType = sc.nextLine().trim().toLowerCase();
            if (eventType.equals("concert") || eventType.equals("sports")
                    || eventType.equals("music") || eventType.equals("festival")) {
                break;
            } else {
                System.out.println("Invalid event type! Please enter: concert, sports, music, or festival");
            }
        }
        System.out.print("Enter location: ");
        String location = sc.nextLine();
        System.out.print("Enter event date (YYYY-MM-DD): ");
        String eventDate = sc.nextLine();

        System.out.print("How many time slots do you want to add? ");
        int numSlots = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter total seats per slot: ");
        int totalSeats = sc.nextInt();
        System.out.print("Enter gold_price: ");
        double gold_price = sc.nextDouble();
        System.out.print("Enter silver_price: ");
        double silver_price = sc.nextDouble();
        System.out.print("Enter platinum_price: ");
        double platinum_price = sc.nextDouble();
        System.out.print("Enter Regular price: ");
        double price = sc.nextDouble();
        sc.nextLine();

        int slotsAdded = 0;
        for (int i = 0; i < numSlots; i++) {
            System.out.print("Enter event time " + (i + 1) + " (HH:MM:SS): ");
            String eventTime = sc.nextLine();

            String query = "INSERT INTO events (event_name, event_type, location, event_date, event_time, total_seats, available_seats, gold_price, silver_price, platinum_price, price) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = dc.prepareStatement(query);
            pstmt.setString(1, eventName);
            pstmt.setString(2, eventType);
            pstmt.setString(3, location);
            pstmt.setString(4, eventDate);
            pstmt.setString(5, eventTime);
            pstmt.setInt(6, totalSeats);
            pstmt.setInt(7, totalSeats);
            pstmt.setDouble(8, gold_price);
            pstmt.setDouble(9, silver_price);
            pstmt.setDouble(10, platinum_price);
            pstmt.setDouble(11, price);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                slotsAdded++;
                System.out.println("Slot " + (i + 1) + " (" + eventTime + ") added successfully!");
            } else {
                System.out.println("Failed to add slot " + (i + 1) + ". Skipping...");
            }
        }

        System.out.println("\nEvent added with " + slotsAdded + " out of " + numSlots + " slots!");
    }
}
