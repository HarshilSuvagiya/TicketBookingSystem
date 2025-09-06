// User.java - Handles user operations
package Ticket_Booking_System.Model;

import Ticket_Booking_System.DBMS.DatabaseConnector;

import java.io.*;
import java.sql.*;
import java.util.InputMismatchException;
import java.util.LinkedList;
import java.util.Scanner;

public class User {

    public static int currentUserId;
    public static String currentUserName;

    // LinkedList to store user details temporarily
    private static LinkedList<UserDetails> userDetailsLinkedList = new LinkedList<>();

    // Inner class to hold user details
    static class UserDetails {

        String name;
        String email;
        String password;
        String phoneNumber;

        UserDetails(String name, String email, String password, String phoneNumber) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.phoneNumber = phoneNumber;
        }
    }

    public static void registerUser(Scanner sc, DatabaseConnector dc) throws SQLException {
        System.out.println("\n=== User Registration ===");
        String name;
        String email;
        String password;
        String phoneNumber; // New field for phone number

        try {
            // Get and validate Name (check for non-empty and contains at least one letter)
            while (true) {
                try {
                    System.out.print("Enter name: ");
                    name = sc.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Name cannot be empty. Please try again.");
                    } else if (!isValidName(name)) {
                        System.out.println(
                                "Name must be 3-50 characters long and contain only letters and spaces. Please try again.");
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    System.out.println("Error reading name. Please try again.");
                    sc.nextLine(); // Clear input buffer
                }
            }

            // Get and validate Email
            while (true) {
                try {
                    System.out.print("Enter email: ");
                    email = sc.nextLine().trim();
                    if (!isValidEmail(email)) {
                        System.out.println("Invalid email format. Please try again.");
                    } else if (isEmailRegistered(email, dc)) {
                        System.out.println("Email is already registered. Please use a different email or login.");
                    } else {
                        break;
                    }
                } catch (SQLException e) {
                    System.out.println("Database error while checking email. Please try again.");
                } catch (Exception e) {
                    System.out.println("Error reading email. Please try again.");
                    sc.nextLine(); // Clear input buffer
                }
            }

            // Get and validate Phone Number
            while (true) {
                try {
                    System.out.print("Enter phone number (10 digits, starts with 6-9): ");
                    phoneNumber = sc.nextLine().trim();
                    if (!isValidPhoneNumber(phoneNumber)) {
                        System.out.println(
                                "Invalid phone number format. Please enter a 10-digit number starting with 6, 7, 8, or 9.");
                    } else if (isPhoneNumberRegistered(phoneNumber, dc)) {
                        System.out.println("Phone number is already registered. Please use a different number.");
                    } else {
                        break;
                    }
                } catch (SQLException e) {
                    System.out.println("Database error while checking phone number. Please try again.");
                } catch (Exception e) {
                    System.out.println("Error reading phone number. Please try again.");
                    sc.nextLine(); // Clear input buffer
                }
            }

            // Get Password (add more complex validation if needed, e.g., min length,
            // special chars)
            while (true) {
                try {
                    System.out.print("Enter password: ");
                    password = sc.nextLine();
                    if (password.length() < 6) { // Simple password length validation
                        System.out.println("Password must be at least 6 characters long.");
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    System.out.println("Error reading password. Please try again.");
                    sc.nextLine(); // Clear input buffer
                }
            }

            // First store in LinkedList
            UserDetails userDetails = new UserDetails(name, email, password, phoneNumber);
            userDetailsLinkedList.add(userDetails);
            System.out.println("User details added to LinkedList. Total users in LinkedList: " + userDetailsLinkedList.size());
            saveLinkListToDatabase(dc);
        } catch (Exception e) {
            System.out.println("Unexpected error during registration: " + e.getMessage());
            throw new SQLException("Registration process failed", e);
        }
    }

    public static void userLogin(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.println("\n=== User Login ===");
        String email = "";
        String password = "";

        try {
            System.out.print("Enter email: ");
            email = scanner.nextLine();
            System.out.print("Enter password: ");
            password = scanner.nextLine();
        } catch (Exception e) {
            System.out.println("Error reading login credentials. Please try again.");
            return;
        }

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT user_id, name FROM users WHERE email = ? AND password = ?";
            pstmt = dbConnector.prepareStatement(query);
            pstmt.setString(1, email);
            pstmt.setString(2, password);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                currentUserId = rs.getInt("user_id");
                currentUserName = rs.getString("name");
                System.out.println("Login successful! Welcome " + currentUserName);
                showUserMenu(scanner, dbConnector);
            } else {
                System.out.println("Invalid email or password!");
            }
        } catch (SQLException e) {
            System.out.println("Database error during login: " + e.getMessage());
            throw e; // Re-throw SQLException as method signature declares it
        } catch (Exception e) {
            System.out.println("Unexpected error during login: " + e.getMessage());
            throw new SQLException("Login process failed", e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.out.println("Error closing result set.");
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.out.println("Error closing database resources.");
                }
            }
        }
    }

    public static void showUserMenu(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        boolean userLoggedIn = true;

        while (userLoggedIn) {
            try {
                System.out.println("\n==== User Menu ====");
                System.out.println("1. View Movies");
                System.out.println("2. View Events");
                System.out.println("3. Book Ticket");
                System.out.println("4. View My Tickets");
                System.out.println("5. View Saved Ticket Files");
                System.out.println("6. Cancel Ticket");
                System.out.println("7. Submit Review");
                System.out.println("8. Update My Profile");
                System.out.println("9. Logout");
                System.out.print("Choose an option: ");

                int choice;
                try {
                    choice = scanner.nextInt();
                    scanner.nextLine(); // Consume newline
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Please enter a number between 1 and 9.");
                    scanner.nextLine(); // Clear invalid input
                    continue;
                }

                try {
                    switch (choice) {
                        case 1:
                            Movie.viewMovies(dbConnector);
                            break;
                        case 2:
                            Event.viewEvents(dbConnector);
                            break;
                        case 3:
                            Ticket.bookTicket(scanner, dbConnector);
                            break;
                        case 4:
                            Ticket.viewUserTickets(dbConnector);
                            break;
                        case 5:
                            viewSavedTicketFiles();
                            break;
                        case 6:
                            Ticket.cancelTicket(scanner, dbConnector);
                            break;
                        case 7:
                            Review.submitReview(scanner, dbConnector);
                            break;
                        case 8:
                            updateUserProfile(scanner, dbConnector);
                            break;
                        case 9:
                            userLoggedIn = false;
                            currentUserId = 0;
                            currentUserName = null;
                            break;
                        default:
                            System.out.println("Invalid option! Please choose a number between 1 and 9.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database error while executing menu option: " + e.getMessage());
                    System.out.println("Please try again or contact support if the issue persists.");
                } catch (Exception e) {
                    System.out.println("Unexpected error while executing menu option: " + e.getMessage());
                    System.out.println("Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in user menu: " + e.getMessage());
                System.out.println("Returning to menu...");
            }
        }
    }

    public static void updateUserProfile(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.println("\n=== Update User Profile ===");
        System.out.println("Current User: " + currentUserName + " (ID: " + currentUserId + ")");

        boolean continueUpdating = true;

        while (continueUpdating) {
            try {
                System.out.println("\nWhat would you like to update?");
                System.out.println("1. Update Name");
                System.out.println("2. Update Email");
                System.out.println("3. Update Phone Number");
                System.out.println("4. Update Password");
                System.out.println("5. Back to User Menu");
                System.out.print("Choose an option: ");

                int updateChoice;
                try {
                    updateChoice = scanner.nextInt();
                    scanner.nextLine(); // Consume newline
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Please enter a number between 1 and 5.");
                    scanner.nextLine(); // Clear invalid input
                    continue;
                }

                try {
                    switch (updateChoice) {
                        case 1:
                            updateUserName(scanner, dbConnector);
                            break;
                        case 2:
                            updateUserEmail(scanner, dbConnector);
                            break;
                        case 3:
                            updateUserPhone(scanner, dbConnector);
                            break;
                        case 4:
                            updateUserPassword(scanner, dbConnector);
                            break;
                        case 5:
                            continueUpdating = false;
                            break;
                        default:
                            System.out.println("Invalid option! Please choose a number between 1 and 5.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                    System.out.println("Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error in update menu: " + e.getMessage());
            }
        }
    }

    private static void updateUserName(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.print("\nEnter new name: ");
        String newName = scanner.nextLine().trim();

        if (newName.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        if (!isValidName(newName)) {
            System.out.println("Invalid name format. Please use 3-50 characters with letters and spaces only.");
            return;
        }

        try {
            String callProcedure = "{CALL updateUserName(?, ?)}";
            CallableStatement cstmt = dbConnector.connection.prepareCall(callProcedure);
            cstmt.setInt(1, currentUserId);
            cstmt.setString(2, newName);

            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                System.out.println(rs.getString("message"));
                // Update current user name
                currentUserName = newName;
            }
            rs.close();
            cstmt.close();
        } catch (SQLException e) {
            System.out.println("Error updating name: " + e.getMessage());
            throw e;
        }
    }

    private static void updateUserEmail(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.print("\nEnter new email: ");
        String newEmail = scanner.nextLine().trim();

        if (!isValidEmail(newEmail)) {
            System.out.println("Invalid email format.");
            return;
        }

        try {
            String callProcedure = "{CALL updateUserEmail(?, ?)}";
            CallableStatement cstmt = dbConnector.connection.prepareCall(callProcedure);
            cstmt.setInt(1, currentUserId);
            cstmt.setString(2, newEmail);

            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                System.out.println(rs.getString("message"));
            }
            rs.close();
            cstmt.close();
        } catch (SQLException e) {
            System.out.println("Error updating email: " + e.getMessage());
            throw e;
        }
    }

    private static void updateUserPhone(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.print("\nEnter new phone number: ");
        String newPhone = scanner.nextLine().trim();

        if (!isValidPhoneNumber(newPhone)) {
            System.out.println("Invalid phone number format. Please enter 10 digits starting with 6-9.");
            return;
        }

        try {
            String callProcedure = "{CALL updateUserPhone(?, ?)}";
            CallableStatement cstmt = dbConnector.connection.prepareCall(callProcedure);
            cstmt.setInt(1, currentUserId);
            cstmt.setString(2, newPhone);

            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                System.out.println(rs.getString("message"));
            }
            rs.close();
            cstmt.close();
        } catch (SQLException e) {
            System.out.println("Error updating phone number: " + e.getMessage());
            throw e;
        }
    }

    private static void updateUserPassword(Scanner scanner, DatabaseConnector dbConnector) throws SQLException {
        System.out.print("\nEnter current password: ");
        String currentPassword = scanner.nextLine();

        // Verify current password
        String verifyQuery = "SELECT password FROM users WHERE user_id = ?";
        PreparedStatement pstmt = dbConnector.prepareStatement(verifyQuery);
        pstmt.setInt(1, currentUserId);
        ResultSet rs = pstmt.executeQuery();

        if (rs.next()) {
            String storedPassword = rs.getString("password");
            if (!storedPassword.equals(currentPassword)) {
                System.out.println("Current password is incorrect.");
                rs.close();
                pstmt.close();
                return;
            }
        }
        rs.close();
        pstmt.close();

        System.out.print("Enter new password (min 6 characters): ");
        String newPassword = scanner.nextLine();

        if (newPassword.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return;
        }

        try {
            String callProcedure = "{CALL updateUserPassword(?, ?)}";
            CallableStatement cstmt = dbConnector.connection.prepareCall(callProcedure);
            cstmt.setInt(1, currentUserId);
            cstmt.setString(2, newPassword);

            ResultSet rs2 = cstmt.executeQuery();
            if (rs2.next()) {
                System.out.println(rs2.getString("message"));
            }
            rs2.close();
            cstmt.close();
        } catch (SQLException e) {
            System.out.println("Error updating password: " + e.getMessage());
            throw e;
        }
    }

    // --- Validation Helper Methods ---
    public static boolean isValidEmail(String email) {
        try {
            if (email == null || email.isEmpty()) {
                return false;
            }

            // Check if email contains exactly one @ symbol
            int atCount = 0;
            int atPosition = -1;
            for (int i = 0; i < email.length(); i++) {
                if (email.charAt(i) == '@') {
                    atCount++;
                    atPosition = i;
                }
            }
            if (atCount != 1 || atPosition == 0 || atPosition == email.length() - 1) {
                return false;
            }

            // Split into local and domain parts
            String localPart = email.substring(0, atPosition);
            String domainPart = email.substring(atPosition + 1);

            // Validate local part (before @)
            if (localPart.isEmpty() || localPart.length() > 64) {
                return false;
            }
            for (int i = 0; i < localPart.length(); i++) {
                char c = localPart.charAt(i);
                if (!Character.isLetterOrDigit(c) && c != '.' && c != '_' && c != '-' && c != '+' && c != '&'
                        && c != '*') {
                    return false;
                }
            }

            // Validate domain part (after @)
            if (domainPart.isEmpty() || domainPart.length() > 255) {
                return false;
            }

            // Check for at least one dot in domain
            boolean hasDot = false;
            for (int i = 0; i < domainPart.length(); i++) {
                if (domainPart.charAt(i) == '.') {
                    hasDot = true;
                    break;
                }
            }
            if (!hasDot) {
                return false;
            }

            // Split domain by dots and validate each part
            String[] domainParts = domainPart.split("\\.");
            if (domainParts.length < 2) {
                return false;
            }

            // Check last part (TLD) - should be 2-7 letters
            String tld = domainParts[domainParts.length - 1];
            if (tld.length() < 2 || tld.length() > 7) {
                return false;
            }
            for (int i = 0; i < tld.length(); i++) {
                if (!Character.isLetter(tld.charAt(i))) {
                    return false;
                }
            }

            // Validate all domain parts
            for (String part : domainParts) {
                if (part.isEmpty()) {
                    return false;
                }
                for (int i = 0; i < part.length(); i++) {
                    char c = part.charAt(i);
                    if (!Character.isLetterOrDigit(c) && c != '-') {
                        return false;
                    }
                }
            }

            return true;
        } catch (Exception e) {
            System.out.println("Error validating email: " + e.getMessage());
            return false;
        }
    }

    public static boolean isEmailRegistered(String email, DatabaseConnector dbConnector) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT COUNT(*) FROM users WHERE email = ?";
            pstmt = dbConnector.prepareStatement(query);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Database error while checking email registration: " + e.getMessage());
            throw e; // Re-throw SQLException as method signature declares it
        } catch (Exception e) {
            System.out.println("Unexpected error while checking email registration: " + e.getMessage());
            throw new SQLException("Email registration check failed", e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.out.println("Error closing result set.");
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.out.println("Error closing database resources.");
                }
            }
        }
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }

        // Check if phone number is exactly 10 digits
        if (phoneNumber.length() != 10) {
            return false;
        }

        // Check if all characters are digits
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                return false;
            }
        }

        // Check if first digit is 6, 7, 8, or 9 (Indian phone number format)
        char firstDigit = phoneNumber.charAt(0);
        if (firstDigit != '6' && firstDigit != '7' && firstDigit != '8' && firstDigit != '9') {
            return false;
        }

        return true;
    }

    public static boolean isPhoneNumberRegistered(String phoneNumber, DatabaseConnector dbConnector)
            throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT COUNT(*) FROM users WHERE phone_number = ?";
            pstmt = dbConnector.prepareStatement(query);
            pstmt.setString(1, phoneNumber);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("Database error while checking phone number registration: " + e.getMessage());
            throw e; // Re-throw SQLException as method signature declares it
        } catch (Exception e) {
            System.out.println("Unexpected error while checking phone number registration: " + e.getMessage());
            throw new SQLException("Phone number registration check failed", e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.out.println("Error closing result set.");
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.out.println("Error closing database resources.");
                }
            }
        }
    }

    public static boolean isValidName(String name) {
        try {
            if (name == null || name.isEmpty()) {
                return false;
            }

            // Check length constraints: minimum 3 characters, maximum 50 characters
            if (name.length() < 3 || name.length() > 50) {
                return false;
            }

            // Check if name contains only letters and spaces (no numbers allowed)
            for (int i = 0; i < name.length(); i++) {
                char c = name.charAt(i);
                if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                    return false;
                }
            }

            // Check if name contains at least one letter
            boolean hasLetter = false;
            for (int i = 0; i < name.length(); i++) {
                char c = name.charAt(i);
                if (Character.isLetter(c)) {
                    hasLetter = true;
                    break;
                }
            }

            return hasLetter;
        } catch (Exception e) {
            System.out.println("Error validating name: " + e.getMessage());
            return false;
        }
    }

    public static void saveLinkListToDatabase(DatabaseConnector db) throws SQLException {
        if (userDetailsLinkedList.isEmpty()) {
            System.out.println("No user details in LinkedList to save.");
            return;
        }

        int savedCount = 0;
        int totalCount = userDetailsLinkedList.size();

        System.out.println("\n=== Saving " + totalCount + " users to database ===");

        while (!userDetailsLinkedList.isEmpty()) {
            UserDetails user = userDetailsLinkedList.poll(); // Remove from front of queue

            try {
                // Check if email is already registered before saving
                if (isEmailRegistered(user.email, db)) {
                    System.out.println("Skipping " + user.name + " - email already registered: " + user.email);
                    continue;
                }

                if (isPhoneNumberRegistered(user.phoneNumber, db)) {
                    System.out.println("Skipping " + user.name + " - phone number already registered: " + user.phoneNumber);
                    continue;
                }

                String query = "INSERT INTO users (name, email, password, phone_number, role) VALUES (?, ?, ?, ?, 'user')";
                PreparedStatement pst = db.prepareStatement(query);
                pst.setString(1, user.name);
                pst.setString(2, user.email);
                pst.setString(3, user.password);
                pst.setString(4, user.phoneNumber);

                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    savedCount++;
                    System.out.println("✓ Saved: " + user.name + " (" + user.email + ")");
                } else {
                    System.out.println("✗ Failed to save: " + user.name);
                }
                pst.close();
            } catch (SQLException e) {
                System.out.println("✗ Database error saving " + user.name + ": " + e.getMessage());
            }
        }

        System.out.println("\nSaved " + savedCount + " out of " + totalCount + " users to database.");
    }

    public static void viewLinklist() {
        System.out.println("\n=== Users in Queue ===");
        if (userDetailsLinkedList.isEmpty()) {
            System.out.println("No users in queue.");
            return;
        }

        int count = 1;
        for (UserDetails user : userDetailsLinkedList) {
            System.out.println(count + ". " + user.name + " (" + user.email + ") - " + user.phoneNumber);
            count++;
        }
        System.out.println("Total users in queue: " + userDetailsLinkedList.size());
    }

    public static void viewSavedTicketFiles() {
        try {
            System.out.println("\n=== Saved Ticket Files ===");
            File currentDir = new File(".");
            File[] files = currentDir.listFiles();

            if (files == null) {
                System.out.println("Error accessing directory.");
                return;
            }

            boolean foundTickets = false;
            String usernamePattern = currentUserName.toLowerCase().replaceAll("\\s+", "_");

            for (File file : files) {
                if (file.isFile() && file.getName().toLowerCase().contains(usernamePattern)
                        && file.getName().endsWith(".txt")) {
                    foundTickets = true;
                    System.out.println("\nTicket File: " + file.getName());
                    System.out.println("─────────────────────────");

                    try (FileReader fr = new FileReader(file); BufferedReader br = new BufferedReader(fr)) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            System.out.println(line);
                        }
                    } catch (IOException e) {
                        System.out.println("Error reading ticket file " + file.getName() + ": " + e.getMessage());
                    }
                    System.out.println();
                }
            }

            if (!foundTickets) {
                System.out.println("No saved ticket files found for user: " + currentUserName);
                System.out.println("Ticket files are created when you book tickets.");
            }

        } catch (Exception e) {
            System.out.println("Error viewing ticket files: " + e.getMessage());
        }
    }
}
