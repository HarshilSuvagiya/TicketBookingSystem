package Ticket_Booking_System.DBMS;

import java.sql.*;

    public class DatabaseConnector {

        public static final String DB_URL = "jdbc:mysql://localhost:3306/ticket_booking";
        public static final String DB_USER = "root";
        public static final String DB_PASSWORD = "";

        public Connection connection;

        public void connect() throws SQLException {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }

        public void disconnect() {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }

        public PreparedStatement prepareStatement(String query) throws SQLException {
            return connection.prepareStatement(query);
        }

        public ResultSet executeQuery(String query) throws SQLException {
            Statement statement = connection.createStatement();
            return statement.executeQuery(query);
        }

        public int executeUpdate(String query) throws SQLException {
            Statement statement = connection.createStatement();
            return statement.executeUpdate(query);
        }
    }

