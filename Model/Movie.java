// Movie.java - Handles movie operations
package Ticket_Booking_System.Model;

import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.sql.*;
import java.util.Scanner;

public class Movie {

    public static void viewMovies(DatabaseConnector dc) throws SQLException {
        System.out.println("\n=== Available Movies ===");
        String query = "SELECT * FROM movies ";//WHERE show_date >= CURDATE() ORDER BY show_date, show_time";
        ResultSet rs = dc.executeQuery(query);

        System.out.println("+------------+----------------------+------------+----------+----------+---------------------+---------------------+--------------+----------------+");
        System.out.println("| Movie ID   | Movie Name           | Type       | Duration | Language | Location            | Show Date           | Show Time    | Available Seats|");
        System.out.println("+------------+----------------------+------------+----------+----------+---------------------+---------------------+--------------+----------------+");

        while (rs.next()) {
            System.out.printf("| %-10s | %-20s | %-10s | %-8s | %-8s | %-19s | %-19s | %-12s | %-14s |\n",
                    rs.getInt("movie_id"),
                    rs.getString("movie_name"),
                    rs.getString("movie_type"),
                    rs.getString("duration"),
                    rs.getString("language"),
                    rs.getString("location"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getInt("available_seats"));
        }
        System.out.println("+------------+----------------------+------------+----------+----------+---------------------+---------------------+--------------+----------------+");
    }

    public static void addMovie(Scanner sc, DatabaseConnector dbConnector) throws SQLException {
        System.out.println("\n=== Add New Movie ===");
        String movieName = null;
        while (true) {
            System.out.print("Enter movie name : ");
            movieName = sc.nextLine().trim();

            if (movieName == "") {
                System.out.println("Invalid Movie Name. Enter it again.");
            } else {
                break;
            }
        }
        System.out.print("Enter movie type (2D/3D/IMAX): ");
        String movieType = sc.nextLine();
        System.out.print("Enter duration (e.g., 2h30m): ");
        String duration = sc.nextLine();
        System.out.print("Enter language: ");
        String language = sc.nextLine();
        System.out.print("Enter location: ");
        String location = sc.nextLine();
        String showDate;
        while (true) {
            System.out.print("Enter show date (YYYY-MM-DD): ");
            showDate = sc.nextLine().trim();

            // Validate date format
            if (showDate.isEmpty()) {
                System.out.println("Date cannot be empty. Please enter date in YYYY-MM-DD format.");
                continue;
            }

            if (!showDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD format (e.g., 2024-01-15).");
                continue;
            }

            // Validate it's a valid calendar date
            try {
                java.time.LocalDate.parse(showDate);
                break; // Valid date, exit loop
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Invalid date. Please enter a valid calendar date in YYYY-MM-DD format.");
            }
        }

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
            System.out.print("Enter show time " + (i + 1) + " (HH:MM:SS): ");
            String showTime = sc.nextLine();

            String query = "INSERT INTO movies (movie_name, movie_type, duration, language, location, show_date, show_time, total_seats, available_seats, gold_price, silver_price, platinum_price, price) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = dbConnector.prepareStatement(query);
            pstmt.setString(1, movieName);
            pstmt.setString(2, movieType);
            pstmt.setString(3, duration);
            pstmt.setString(4, language);
            pstmt.setString(5, location);
            pstmt.setString(6, showDate);
            pstmt.setString(7, showTime);
            pstmt.setInt(8, totalSeats);
            pstmt.setInt(9, totalSeats);
            pstmt.setDouble(10, gold_price);
            pstmt.setDouble(11, silver_price);
            pstmt.setDouble(12, platinum_price);
            pstmt.setDouble(13, price);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                slotsAdded++;
                System.out.println("Slot " + (i + 1) + " (" + showTime + ") added successfully!");
            } else {
                System.out.println("Failed to add slot " + (i + 1) + ". Skipping...");
            }
        }

        System.out.println("\nMovie added with " + slotsAdded + " out of " + numSlots + " slots!");
    }
}
