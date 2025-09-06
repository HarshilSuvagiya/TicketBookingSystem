// RefundPolicy.java - Handles refund calculations
package Ticket_Booking_System.Model;

import java.time.Duration;
import java.time.LocalDateTime;

public class RefundPolicy {

    public static double calculateRefund(LocalDateTime bookingTime, LocalDateTime cancelTime, double price) {
        Duration duration = Duration.between(bookingTime, cancelTime);
        if (duration.toHours() >= 24) {
            return price; // 100% refund
        } else {
            return price * 0.5; // 50% refund
        }
    }
}
