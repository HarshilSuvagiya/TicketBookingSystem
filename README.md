# 🎟️ Ticket Booking System

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-blue?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active-brightgreen?style=for-the-badge)

A comprehensive, enterprise-level Console-based Ticket Booking System developed in **Java**. This robust platform seamlessly facilitates the booking process for two primary entertainment categories: **Movies** and **Events**. Powered by a resilient **MySQL** database architecture, it offers a secure and efficient experience for both end-users and administrators.

---

## 🌟 Key Features

### 👤 User Capabilities
- **Secure Authentication:** Registration and robust login mechanisms.
- **Dynamic Profile Management:** Update personal details via optimized SQL Stored Procedures.
- **Comprehensive Booking:** Seamlessly book tickets for various Movies and Events.
- **Tiered Seating/Pricing:** Support for distinct seat categories (e.g., Gold, Silver, Platinum).
- **Interactive Reviews:** Rate (1-5 stars) and review attended events and movies.

### 🛡️ Admin Capabilities
- **Centralized Dashboard:** Secure admin portal to oversee operations.
- **Inventory Management:** Add, update, and schedule new Movies and Events.
- **Automated Validation:** SQL Triggers constantly validate constraints, such as ensuring movie durations do not exceed 3 hours.

---

## 🛠️ Technology Stack

| Technology | Description |
| :--- | :--- |
| **Java** | Core application logic (Console-based UI) |
| **JDBC** | Middleware for reliable Java-to-Database connectivity |
| **MySQL** | Relational database handling all persistent data storage |

---

## 📂 Project Structure

```text
TicketBookingSystem-main/
│
├── DBMS/
│   └── DatabaseConnector.java      # JDBC connection establishment & pooling
│
├── Model/
│   ├── Admin.java                  # Administrator privileges & operations
│   ├── User.java                   # User session & profile management
│   ├── Ticket.java                 # Ticket booking logic & invoice generation
│   ├── Event.java                  # Event-specific operations
│   ├── Movie.java                  # Movie-specific operations
│   ├── Review.java                 # Ratings & Feedback system
│   ├── RefundPolicy.java           # Cancellation & Refund protocols
│   └── ticket_booking.sql         # Comprehensive Database Schema, Triggers, & Procedures
│
└── Main.java                       # Application Entry Point
```

---

## 🚀 Getting Started

### Prerequisites
1. **Java Development Kit (JDK):** Version 8 or higher.
2. **MySQL Server:** Installed and actively running.
3. **Database Driver:** MySQL Connector/J driver included in your runtime classpath.

### ⚙️ Database Configuration
1. Open your MySQL client or terminal.
2. Execute the provided SQL script to construct the environment:
   ```bash
   mysql -u root -p < Model/ticket_booking.sql
   ```
3. Update the `DatabaseConnector.java` file with your specific database credentials (username and password).

### ▶️ Running the Application
1. Compile the Java files:
   ```bash
   javac -d out DBMS/*.java Model/*.java Main.java
   ```
2. Execute the Main class:
   ```bash
   java -cp out;path/to/mysql-connector.jar Ticket_Booking_System.Main
   ```
*(Note: Replace `path/to/mysql-connector.jar` with the actual path to your JDBC driver).*

---

## 🛡️ Database Architecture Highlights
The core of this system relies on an intricately designed relational database that ensures data integrity and high performance:
- **ACID Compliance:** Ensures reliable transaction processing for bookings.
- **Stored Procedures:** Used for critical processes (e.g., `updateUserEmail`, `updateUserPassword`) to mitigate SQL injection risks.
- **Triggers:** Includes real-time validation (e.g., `check_movie_duration`) ensuring complex business rules are met prior to data insertion.
- **Cascading Constraints:** Maintains strong referential integrity across Users, Tickets, and Reviews.

---

## 💼 Contributing
This project is built using standard enterprise object-oriented principles. Contributions to enhance features or refactor the codebase are highly encouraged. Please strictly adhere to standard Java coding conventions and ensure any new database migrations are documented.

---

<div align="center">
  <b>Engineered with precision for a seamless booking experience.</b>
</div>
