// Ticket.java - Handles ticket operations
package Ticket_Booking_System.Model;
import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.io.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Custom exception for seat availability
class SeatNotAvailableException extends Exception {

    public SeatNotAvailableException(String message) {
        super(message);
    }
}

public class Ticket {

    public static int ROWS = 5;
    public static int COLS = 10;
    public static Map<Character, String> SEAT_TYPES = Map.of(
            'A', "Platinum",
            'B', "Gold",
            'C', "Gold",
            'D', "Silver",
            'E', "Silver",
            'F', "Silver");

    synchronized public static void bookTicket(Scanner sc, DatabaseConnector dc) throws SQLException {
        try {
            System.out.println("\n=== Book Ticket ===");
            System.out.println("1. Book Movie Ticket");
            System.out.println("2. Book Event Ticket");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                Movie.viewMovies(dc);
                System.out.print("Enter Movie ID to book: ");
                int movieId = sc.nextInt();
                sc.nextLine();
                showSeating(dc, "movie", movieId, sc);
            } else if (choice == 2) {
                Event.viewEvents(dc);
                System.out.print("Enter Event ID to book: ");
                int eventId = sc.nextInt();
                sc.nextLine();
                showSeating(dc, "event", eventId, sc);
            } else {
                System.out.println("Invalid option!");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input! Please enter a valid number.");
            sc.nextLine(); // Clear invalid input
        } catch (SeatNotAvailableException e) {
            System.out.println("Seat availability error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error during booking: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.out.println("Error during ticket booking: " + e.getMessage());
        }
    }

    synchronized public static void showSeating(DatabaseConnector dbConnector, String category, int refId, Scanner scanner)
            throws SQLException, SeatNotAvailableException {

        Set<String> bookedSeats = getBookedSeats(dbConnector, category, refId);
        Map<String, Double> priceMap = getPriceMap(dbConnector, category, refId);

        System.out.println("\n==== Available Seats ====");
        System.out.println("     " + String.join(" ", "A B C D E F G H I J".split(" ")));

        for (int row = 1; row <= ROWS; row++) {
            System.out.print(row + "  [ ");
            for (char col = 'A'; col < 'A' + COLS; col++) {
                String seat = row + "" + col;
                System.out.print(bookedSeats.contains(seat) ? "✓ " : "■ ");
            }
            System.out.println("]");
        }

        System.out.println("\n✓ = Booked    ■ = Available");
        System.out.println("\n=== Seat Types ===");
        priceMap.forEach((type, price) -> System.out.printf("%-8s: ₹%.2f\n", type, price));

        String seatNo;
        boolean validSeat = false;

        do {
            System.out.print("\nEnter Seat Number (e.g., 1A): ");
            seatNo = scanner.nextLine().toUpperCase();

            if (!seatNo.matches("[1-5][A-J]")) {
                System.out.println("Invalid seat format! Use format like 1A, 2B, etc.");
                continue;
            }

            if (bookedSeats.contains(seatNo)) {
                throw new SeatNotAvailableException("Seat " + seatNo + " is already booked! Please choose another seat.");
            } else {
                validSeat = true;
            }
        } while (!validSeat);

        completeBooking(dbConnector, category, refId, seatNo, scanner);
    }

    synchronized public static Set<String> getBookedSeats(DatabaseConnector dbConnector, String category, int refId)
            throws SQLException {

        Set<String> bookedSeats = new HashSet<>();
        String query = "SELECT seat_no FROM tickets WHERE category = ? AND ref_id = ? AND status = 'confirmed'";

        PreparedStatement pstmt = dbConnector.prepareStatement(query);
        pstmt.setString(1, category);
        pstmt.setInt(2, refId);

        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            bookedSeats.add(rs.getString("seat_no"));
        }

        return bookedSeats;
    }

    synchronized public static Map<String, Double> getPriceMap(DatabaseConnector dbConnector, String category, int refId)
            throws SQLException {

        String table = category.equals("movie") ? "movies" : "events";
        String query = "SELECT gold_price, silver_price, platinum_price, price FROM " + table
                + " WHERE " + (category.equals("movie") ? "movie_id" : "event_id") + " = ?";

        PreparedStatement pstmt = dbConnector.prepareStatement(query);
        pstmt.setInt(1, refId);
        ResultSet rs = pstmt.executeQuery();

        Map<String, Double> prices = new HashMap<>();
        if (rs.next()) {
            prices.put("Platinum", rs.getDouble("platinum_price"));
            prices.put("Gold", rs.getDouble("gold_price"));
            prices.put("Silver", rs.getDouble("silver_price"));
            prices.put("Regular", rs.getDouble("price"));
        }
        return prices;
    }

    synchronized public static String getSeatType(String seatNo) {
        return SEAT_TYPES.getOrDefault(seatNo.charAt(1), "Regular");
    }

    synchronized public static void completeBooking(DatabaseConnector dbConnector, String category, int refId,
                                                    String seatNo, Scanner scanner) throws SQLException {

        Map<String, Double> priceMap = getPriceMap(dbConnector, category, refId);
        String seatType = getSeatType(seatNo);
        double price = priceMap.get(seatType);

        System.out.printf("\nSeat: %s (%s)\nPrice: ₹%.2f\n", seatNo, seatType, price);
        System.out.print("Confirm booking? (Y/N): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("Y")) {
            System.out.println("\nSelect Payment Method:");
            System.out.println("1. UPI");
            System.out.println("2. Credit/Debit Card");
            System.out.print("Choose (1-2): ");
            int paymentChoice = scanner.nextInt();
            scanner.nextLine();

            String paymentMode = (paymentChoice == 1) ? "UPI" : "Card";

            String query = "INSERT INTO tickets (user_id, category, ref_id, seat_no, seat_type, price, payment_mode, booking_time, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), 'confirmed')";

            PreparedStatement pstmt = dbConnector.prepareStatement(query);
            pstmt.setInt(1, User.currentUserId);
            pstmt.setString(2, category);
            pstmt.setInt(3, refId);
            pstmt.setString(4, seatNo);
            pstmt.setString(5, seatType);
            pstmt.setDouble(6, price);
            pstmt.setString(7, paymentMode);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Get the generated ticket ID
                String getTicketIdQuery = "SELECT LAST_INSERT_ID() as ticket_id";
                PreparedStatement ticketIdPstmt = dbConnector.prepareStatement(getTicketIdQuery);
                ResultSet ticketIdRs = ticketIdPstmt.executeQuery();
                int ticketId = 0;
                if (ticketIdRs.next()) {
                    ticketId = ticketIdRs.getInt("ticket_id");
                }

                String updateQuery = "UPDATE " + (category.equals("movie") ? "movies" : "events")
                        + " SET available_seats = available_seats - 1 WHERE "
                        + (category.equals("movie") ? "movie_id" : "event_id") + " = ?";

                PreparedStatement updatePstmt = dbConnector.prepareStatement(updateQuery);
                updatePstmt.setInt(1, refId);
                updatePstmt.executeUpdate();

                System.out.println("\n=== Booking Confirmed ===");
                System.out.printf("Seat: %s (%s)\n", seatNo, seatType);
                System.out.printf("Price: ₹%.2f\n", price);
                System.out.println("Payment: " + paymentMode);

                // Print ticket on console and save to file
                printTicket(dbConnector, category, refId, seatNo);
                saveTicketToFile(dbConnector, category, refId, seatNo, seatType, price, paymentMode, ticketId);
            } else {
                System.out.println("Booking failed. Please try again.");
            }
        } else {
            System.out.println("Booking cancelled.");
        }
    }

    synchronized public static void printTicket(DatabaseConnector dbConnector, String category, int refId, String seatNo)
            throws SQLException {

        String nameQuery = category.equals("movie")
                ? "SELECT movie_name, show_date, show_time FROM movies WHERE movie_id = ?"
                : "SELECT event_name, event_date as show_date, event_time as show_time FROM events WHERE event_id = ?";

        PreparedStatement pstmt = dbConnector.prepareStatement(nameQuery);
        pstmt.setInt(1, refId);
        ResultSet rs = pstmt.executeQuery();

        if (rs.next()) {
            String seatType = getSeatType(seatNo);
            System.out.println("\n======= YOUR TICKET =======");
            System.out.println("Event: " + rs.getString(1));
            System.out.println("Date: " + rs.getDate("show_date"));
            System.out.println("Time: " + rs.getTime("show_time"));
            System.out.printf("Seat: %s (%s)\n", seatNo, seatType);
            System.out.println("User: " + User.currentUserName);
            System.out.println("===========================");
        }
    }

    synchronized public static void saveTicketToFile(DatabaseConnector dbConnector, String category, int refId,
                                                     String seatNo, String seatType, double price,
                                                     String paymentMode, int ticketId) {
        try {
            String nameQuery = category.equals("movie")
                    ? "SELECT movie_name, show_date, show_time FROM movies WHERE movie_id = ?"
                    : "SELECT event_name, event_date as show_date, event_time as show_time FROM events WHERE event_id = ?";

            PreparedStatement pstmt = dbConnector.prepareStatement(nameQuery);
            pstmt.setInt(1, refId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String eventName = rs.getString(1);
                String showDate = rs.getDate("show_date").toString();
                String showTime = rs.getTime("show_time").toString();

                // Create filename with ticketId and username
                String username = User.currentUserName.toLowerCase().replaceAll("\\s+", "_");
                String filename = ticketId + "_" + username + ".txt";

                // Create file content
                StringBuilder ticketContent = new StringBuilder();
                ticketContent.append("═══════════════════════════════════════\n");
                ticketContent.append("                YOUR TICKET               \n");
                ticketContent.append("═══════════════════════════════════════\n");
                ticketContent.append("Ticket ID    : ").append(ticketId).append("\n");
                ticketContent.append("Event/Movie  : ").append(eventName).append("\n");
                ticketContent.append("Date         : ").append(showDate).append("\n");
                ticketContent.append("Time         : ").append(showTime).append("\n");
                ticketContent.append("Seat Number  : ").append(seatNo).append("\n");
                ticketContent.append("Seat Type    : ").append(seatType).append("\n");
                ticketContent.append("Price        : ₹").append(String.format("%.2f", price)).append("\n");
                ticketContent.append("Payment Mode : ").append(paymentMode).append("\n");
                ticketContent.append("Customer     : ").append(User.currentUserName).append("\n");
                ticketContent.append("Booking Time : ")
                        .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")))
                        .append("\n");
                ticketContent.append("═══════════════════════════════════════\n");
                ticketContent.append("        Thank you for booking!          \n");
                ticketContent.append("═══════════════════════════════════════\n");

                // Write to file using FileWriter
                try (FileWriter fw = new FileWriter(filename); BufferedWriter bw = new BufferedWriter(fw)) {

                    bw.write(ticketContent.toString());
                    System.out.println("\n✓ Ticket saved to file: " + filename);

                } catch (IOException e) {
                    System.out.println("Error creating ticket file: " + e.getMessage());
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error while creating ticket file: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error creating ticket file: " + e.getMessage());
        }
    }

    // ====== Keep your existing methods below ======
    synchronized public static void viewUserTickets(DatabaseConnector dbConnector) throws SQLException {
        // Keep your existing implementation
        System.out.println("\n=== My Tickets ===");
        String query = "SELECT t.ticket_id, "
                + "CASE WHEN t.category = 'movie' THEN m.movie_name ELSE e.event_name END as item_name, "
                + "t.seat_no, t.price, t.payment_mode, t.booking_time, t.status "
                + "FROM tickets t "
                + "LEFT JOIN movies m ON t.ref_id = m.movie_id AND t.category = 'movie' "
                + "LEFT JOIN events e ON t.ref_id = e.event_id AND t.category = 'event' "
                + "WHERE t.user_id = ?";

        PreparedStatement pstmt = dbConnector.prepareStatement(query);
        pstmt.setInt(1, User.currentUserId);
        ResultSet rs = pstmt.executeQuery();

        System.out.println(
                "+------------+----------------------+---------+-------+--------------+---------------------+-----------+");
        System.out.println(
                "| Ticket ID  | Item                 | Seat No | Price | Payment Mode | Booking Time        | Status    |");
        System.out.println(
                "+------------+----------------------+---------+-------+--------------+---------------------+-----------+");

        while (rs.next()) {
            System.out.printf("| %-10s | %-20s | %-7s | %-5s | %-12s | %-19s | %-9s |\n",
                    rs.getString("ticket_id"),
                    rs.getString("item_name"),
                    rs.getString("seat_no"),
                    rs.getString("price"),
                    rs.getString("payment_mode"),
                    rs.getString("booking_time"),
                    rs.getString("status"));
        }
        System.out.println(
                "+------------+----------------------+---------+-------+--------------+---------------------+-----------+");
    }

    synchronized public static void cancelTicket(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        // Keep your existing implementation
        viewUserTickets(dbConnector);
        System.out.print("\nEnter Ticket ID to cancel (or 0 to cancel): ");
        int ticketId = scanner.nextInt();
        scanner.nextLine();

        if (ticketId == 0) {
            return;
        }

        // Get ticket details
        String ticketQuery = "SELECT category, ref_id, price, booking_time FROM tickets WHERE ticket_id = ? AND user_id = ? AND status = 'confirmed'";
        PreparedStatement ticketPstmt = dbConnector.prepareStatement(ticketQuery);
        ticketPstmt.setInt(1, ticketId);
        ticketPstmt.setInt(2, User.currentUserId);
        ResultSet ticketRs = ticketPstmt.executeQuery();

        if (ticketRs.next()) {
            String category = ticketRs.getString("category");
            int refId = ticketRs.getInt("ref_id");
            double price = ticketRs.getDouble("price");
            LocalDateTime bookingTime = ticketRs.getTimestamp("booking_time").toLocalDateTime();

            // Calculate refund amount
            double refundAmount = RefundPolicy.calculateRefund(bookingTime, LocalDateTime.now(), price);

            // Update ticket status
            String updateQuery = "UPDATE tickets SET status = 'cancelled' WHERE ticket_id = ?";
            PreparedStatement updatePstmt = dbConnector.prepareStatement(updateQuery);
            updatePstmt.setInt(1, ticketId);
            int rowsAffected = updatePstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Update available seats
                String updateSeatsQuery;
                if (category.equals("movie")) {
                    updateSeatsQuery = "UPDATE movies SET available_seats = available_seats + 1 WHERE movie_id = ?";
                } else {
                    updateSeatsQuery = "UPDATE events SET available_seats = available_seats + 1 WHERE event_id = ?";
                }

                PreparedStatement updateSeatsPstmt = dbConnector.prepareStatement(updateSeatsQuery);
                updateSeatsPstmt.setInt(1, refId);
                updateSeatsPstmt.executeUpdate();

                System.out.println("Ticket cancelled successfully!");
                System.out.printf("Refund amount: ₹%.2f (%.0f%% of original price)\n",
                        refundAmount, (refundAmount / price) * 100);
            } else {
                System.out.println("Failed to cancel ticket. Please try again.");
            }
        } else {
            System.out.println("Invalid Ticket ID or ticket already cancelled!");
        }
    }
}
