// Admin.java - Handles admin operations
package Ticket_Booking_System.Model;

import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.sql.*;
import java.util.Scanner;
import java.util.InputMismatchException;

public class Admin {

    public static void adminLogin(Scanner sc, DatabaseConnector dc) {
        try {
            System.out.println("\n=== Admin Login ===");
            System.out.print("Enter admin email: ");
            String email = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();

            String query = "SELECT user_id FROM users WHERE email = ? AND password = ? AND role = 'admin'";
            PreparedStatement pst = dc.prepareStatement(query);
            pst.setString(1, email);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                System.out.println("Admin login successful!");
                showAdminMenu(sc, dc);
            } else {
                System.out.println("Invalid admin credentials!");
            }
        } catch (SQLException e) {
            System.out.println("Database error during admin login: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error during admin login: " + e.getMessage());
        }
    }

    public static void showAdminMenu(Scanner scanner, DatabaseConnector dc) {
        boolean adminLoggedIn = true;

        while (adminLoggedIn) {
            try {
                System.out.println("\n==== Admin Menu ====");
                System.out.println("1. Add Movie");
                System.out.println("2. Add Event");
                System.out.println("3. View All Bookings");
                System.out.println("4. View Revenue");
                System.out.println("5. Manage Reviews");
                System.out.println("6. Logout");
                System.out.print("Choose an option: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        Movie.addMovie(scanner, dc);
                        break;
                    case 2:
                        Event.addEvent(scanner, dc);
                        break;
                    case 3:
                        Admin.viewAllBookings(dc);
                        break;
                    case 4:
                        Admin.viewRevenue(dc);
                        break;
                    case 5:
                        Admin.manageReviews(scanner, dc);
                        break;
                    case 6:
                        adminLoggedIn = false;
                        break;
                    default:
                        System.out.println("Invalid option!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine(); // Clear invalid input
            } catch (Exception e) {
                System.out.println("Error in admin menu: " + e.getMessage());
            }
        }
    }

    public static void viewAllBookings(DatabaseConnector dbConnector) {
        try {
            System.out.println("\n=== All Bookings ===");
            String query = "SELECT t.ticket_id, u.name as user_name, "
                    + "CASE WHEN t.category = 'movie' THEN m.movie_name ELSE e.event_name END as item_name, "
                    + "t.seat_no, t.price, t.booking_time, t.status "
                    + "FROM tickets t "
                    + "LEFT JOIN users u ON t.user_id = u.user_id "
                    + "LEFT JOIN movies m ON t.ref_id = m.movie_id AND t.category = 'movie' "
                    + "LEFT JOIN events e ON t.ref_id = e.event_id AND t.category = 'event'";

            ResultSet rs = dbConnector.executeQuery(query);

            System.out.println(
                    "+------------+------------------+----------------------+---------+-------+---------------------+--------+");
            System.out.println(
                    "| Ticket ID  | Customer Name    | Item                 | Seat No | Price | Booking Time        | Status |");
            System.out.println(
                    "+------------+------------------+----------------------+---------+-------+---------------------+--------+");

            while (rs.next()) {
                System.out.printf("| %-10s | %-16s | %-20s | %-7s | %-5s | %-19s | %-6s |\n",
                        rs.getString("ticket_id"),
                        rs.getString("user_name"),
                        rs.getString("item_name"),
                        rs.getString("seat_no"),
                        rs.getString("price"),
                        rs.getString("booking_time"),
                        rs.getString("status"));
            }
            System.out.println(
                    "+------------+------------------+----------------------+---------+-------+---------------------+--------+");
        } catch (SQLException e) {
            System.out.println("Database error while viewing bookings: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error while viewing bookings: " + e.getMessage());
        }
    }

    public static void viewRevenue(DatabaseConnector dbConnector) {
        try {
            System.out.println("\n=== Revenue Report ===");

            // Total revenue
            String totalQuery = "SELECT SUM(price) as total FROM tickets WHERE status = 'confirmed'";
            ResultSet totalRs = dbConnector.executeQuery(totalQuery);
            if (totalRs.next()) {
                System.out.println("Total Revenue: ₹" + totalRs.getDouble("total"));
            }

            // Revenue by category
            System.out.println("\nRevenue by Category:");
            String categoryQuery = "SELECT category, SUM(price) as revenue FROM tickets WHERE status = 'confirmed' GROUP BY category";
            ResultSet categoryRs = dbConnector.executeQuery(categoryQuery);

            System.out.println("+-----------+----------+");
            System.out.println("| Category  | Revenue  |");
            System.out.println("+-----------+----------+");
            while (categoryRs.next()) {
                System.out.printf("| %-9s | %-8s |\n",
                        categoryRs.getString("category"),
                        "₹" + categoryRs.getDouble("revenue"));
            }
            System.out.println("+-----------+----------+");
        } catch (SQLException e) {
            System.out.println("Database error while viewing revenue: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error while viewing revenue: " + e.getMessage());
        }
    }

    public static void manageReviews(Scanner scanner, DatabaseConnector dbConnector) {
        try {
            System.out.println("\n=== Review Management ===");
            String query = "SELECT r.review_id, u.name as user_name, "
                    + "CASE WHEN r.category = 'movie' THEN m.movie_name ELSE e.event_name END as item_name, "
                    + "r.rating, r.comment, r.timestamp "
                    + "FROM reviews r "
                    + "LEFT JOIN users u ON r.user_id = u.user_id "
                    + "LEFT JOIN movies m ON r.ref_id = m.movie_id AND r.category = 'movie' "
                    + "LEFT JOIN events e ON r.ref_id = e.event_id AND r.category = 'event'";

            ResultSet rs = dbConnector.executeQuery(query);

            System.out.println(
                    "+------------+------------------+----------------------+--------+--------------------------------+---------------------+");
            System.out.println(
                    "| Review ID  | Customer Name    | Item                 | Rating | Comment                        | Time                |");
            System.out.println(
                    "+------------+------------------+----------------------+--------+--------------------------------+---------------------+");

            while (rs.next()) {
                System.out.printf("| %-10s | %-16s | %-20s | %-6s | %-30s | %-19s |\n",
                        rs.getString("review_id"),
                        rs.getString("user_name"),
                        rs.getString("item_name"),
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getString("timestamp"));
            }
            System.out.println(
                    "+------------+------------------+----------------------+--------+--------------------------------+---------------------+");

            System.out.print("\nEnter Review ID to delete (or 0 to cancel): ");
            int reviewId = scanner.nextInt();
            scanner.nextLine();

            if (reviewId > 0) {
                String deleteQuery = "DELETE FROM reviews WHERE review_id = ?";
                PreparedStatement pst = dbConnector.prepareStatement(deleteQuery);
                pst.setInt(1, reviewId);

                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Review deleted successfully!");
                } else {
                    System.out.println("Failed to delete review. Invalid Review ID.");
                }
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        } catch (SQLException e) {
            System.out.println("Database error while managing reviews: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error while managing reviews: " + e.getMessage());
        }
    }
}
