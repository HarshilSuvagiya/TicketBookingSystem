// Main.java - Entry point of the application
package Ticket_Booking_System;

import Ticket_Booking_System.DBMS.DatabaseConnector;
import Ticket_Booking_System.Model.*;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        DatabaseConnector dc = null;
        Scanner sc = null;

        try {

            dc = new DatabaseConnector();
            dc.connect();

            sc = new Scanner(System.in);
            boolean running = true;

            while (running) {
                try {
                    System.out.println("\n==== Ticket Booking System ====");
                    System.out.println("1. User Login");
                    System.out.println("2. User Registration");
                    System.out.println("3. Admin Login");
                    System.out.println("4. Exit");
                    System.out.print("Choose an option: ");

                    int choice = sc.nextInt();
                    sc.nextLine(); // Consume newline

                    switch (choice) {
                        case 1:
                            try {
                                User.userLogin(sc, dc);
                            } catch (SQLException e) {
                                System.out.println("Error during login: " + e.getMessage());
                            } catch (Exception e) {
                                System.out.println("Unexpected error during login: " + e.getMessage());
                            }
                            break;
                        case 2:
                            try {
                                User.registerUser(sc, dc);
                            } catch (SQLException e) {
                                System.out.println("Error during registration: " + e.getMessage());
                            } catch (Exception e) {
                                System.out.println("Unexpected error during registration: " + e.getMessage());
                            }
                            break;
                        case 3:
                            try {

                                Admin.adminLogin(sc, dc);
                            } catch (Exception e) {
                                System.out.println("Unexpected error during admin login: " + e.getMessage());
                            }
                            break;
                        case 4:
                            running = false;
                            System.out.println("Thank you for using Ticket Booking System!");
                            break;
                        default:
                            System.out.println("Invalid option! Please choose 1-4.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Please enter a valid number.");
                    sc.nextLine(); // Clear the invalid input
                } catch (Exception e) {
                    System.out.println("An unexpected error occurred in main menu: " + e.getMessage());
                    sc.nextLine(); // Clear any remaining input
                }
            }

        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            System.out.println("Please check your database configuration and try again.");
        } catch (Exception e) {
            System.out.println("Application startup error: " + e.getMessage());
        } finally {
            // Cleanup resources in finally block
            try {
                if (sc != null) {
                    sc.close();
                }
                if (dc != null) {
                    dc.disconnect();
                }
            } catch (Exception e) {
                System.out.println("Error during cleanup: " + e.getMessage());
            }
        }
    }
}
