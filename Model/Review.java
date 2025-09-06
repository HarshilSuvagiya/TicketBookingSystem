// Review.java - Handles review operations
package Ticket_Booking_System.Model;

import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.sql.*;
import java.util.Scanner;

public class Review {

    public static void submitReview(Scanner sc, DatabaseConnector dc) throws SQLException {
        // First show user's booked tickets
        System.out.println("\n=== My Tickets Available for Review ===");
        String query = "SELECT t.ticket_id, "
                + "CASE WHEN t.category = 'movie' THEN m.movie_name ELSE e.event_name END as item_name, "
                + "t.category, t.ref_id "
                + "FROM tickets t "
                + "LEFT JOIN movies m ON t.ref_id = m.movie_id AND t.category = 'movie' "
                + "LEFT JOIN events e ON t.ref_id = e.event_id AND t.category = 'event' "
                + "WHERE t.user_id = ? AND t.status = 'confirmed' AND "
                + "NOT EXISTS (SELECT 1 FROM reviews r WHERE r.user_id = t.user_id AND r.category = t.category AND r.ref_id = t.ref_id)";

        PreparedStatement pstmt = dc.prepareStatement(query);
        pstmt.setInt(1, User.currentUserId);
        ResultSet rs = pstmt.executeQuery();

        System.out.println("+------------+----------------------+-----------+");
        System.out.println("| Ticket ID  | Item                 | Category  |");
        System.out.println("+------------+----------------------+-----------+");

        boolean hasTickets = false;
        while (rs.next()) {
            hasTickets = true;
            System.out.printf("| %-10s | %-20s | %-9s |\n",
                    rs.getString("ticket_id"),
                    rs.getString("item_name"),
                    rs.getString("category"));
        }
        System.out.println("+------------+----------------------+-----------+");

        if (!hasTickets) {
            System.out.println("No tickets available for review.");
            return;
        }

        System.out.print("\nEnter Ticket ID to review (or 0 to cancel): ");
        int ticketId = sc.nextInt();
        sc.nextLine();

        if (ticketId == 0) {
            return;
        }

        // Get ticket details to confirm
        String ticketQuery = "SELECT category, ref_id FROM tickets WHERE ticket_id = ? AND user_id = ?";
        PreparedStatement ticketPstmt = dc.prepareStatement(ticketQuery);
        ticketPstmt.setInt(1, ticketId);
        ticketPstmt.setInt(2, User.currentUserId);
        ResultSet ticketRs = ticketPstmt.executeQuery();

        if (ticketRs.next()) {
            String category = ticketRs.getString("category");
            int refId = ticketRs.getInt("ref_id");

            // Check if review already exists
            String checkReviewQuery = "SELECT 1 FROM reviews WHERE user_id = ? AND category = ? AND ref_id = ?";
            PreparedStatement checkPstmt = dc.prepareStatement(checkReviewQuery);
            checkPstmt.setInt(1, User.currentUserId);
            checkPstmt.setString(2, category);
            checkPstmt.setInt(3, refId);
            ResultSet checkRs = checkPstmt.executeQuery();

            if (checkRs.next()) {
                System.out.println("You've already reviewed this item!");
                return;
            }

            // Get review details
            System.out.print("Enter rating (1-5 stars): ");
            int rating = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter your review comment: ");
            String comment = sc.nextLine();

            // Insert review
            String insertQuery = "INSERT INTO reviews (user_id, category, ref_id, rating, comment, timestamp) "
                    + "VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement insertPstmt = dc.prepareStatement(insertQuery);
            insertPstmt.setInt(1, User.currentUserId);
            insertPstmt.setString(2, category);
            insertPstmt.setInt(3, refId);
            insertPstmt.setInt(4, rating);
            insertPstmt.setString(5, comment);

            int rowsAffected = insertPstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Thank you for your review!");
            } else {
                System.out.println("Failed to submit review. Please try again.");
            }
        } else {
            System.out.println("Invalid Ticket ID!");
        }
    }
}
