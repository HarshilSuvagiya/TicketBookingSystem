-- SQL script for Ticket Booking System Database
-- Database: ticket_booking

CREATE DATABASE IF NOT EXISTS ticket_booking;
USE ticket_booking;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    role VARCHAR(20) DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Movies table
CREATE TABLE IF NOT EXISTS movies (
    movie_id INT AUTO_INCREMENT PRIMARY KEY,
    movie_name VARCHAR(100) NOT NULL,
    movie_type VARCHAR(10) NOT NULL,
    duration VARCHAR(10) NOT NULL,
    language VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    gold_price DOUBLE NOT NULL,
    silver_price DOUBLE NOT NULL,
    platinum_price DOUBLE NOT NULL,
    price DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Events table
CREATE TABLE IF NOT EXISTS events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    event_name VARCHAR(100) NOT NULL,
    event_type VARCHAR(20) NOT NULL,
    location VARCHAR(100) NOT NULL,
    event_date DATE NOT NULL,
    event_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    gold_price DOUBLE NOT NULL,
    silver_price DOUBLE NOT NULL,
    platinum_price DOUBLE NOT NULL,
    price DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tickets table
CREATE TABLE IF NOT EXISTS tickets (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(10) NOT NULL,
    ref_id INT NOT NULL,
    seat_no VARCHAR(5) NOT NULL,
    seat_type VARCHAR(20) NOT NULL,
    price DOUBLE NOT NULL,
    payment_mode VARCHAR(20) NOT NULL,
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Reviews table
CREATE TABLE reviews (
    review_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(10) CHECK (category IN ('movie','event')) NOT NULL,
    ref_id INT NOT NULL, -- movie_id or event_id
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    timestamp TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Insert default admin user
INSERT INTO users (name, email, password, role) 
VALUES ('Rohit', 'rohit@gmail.com', 'rohit@007', 'admin');

-- Stored Procedures for User Updates
DELIMITER //

-- Procedure to update user name
CREATE PROCEDURE updateUserName(IN p_user_id INT, IN p_new_name VARCHAR(50))
BEGIN
    UPDATE users SET name = p_new_name WHERE user_id = p_user_id;
    SELECT 'Name updated successfully' as message;
END //

-- Procedure to update user email with validation
CREATE PROCEDURE updateUserEmail(IN p_user_id INT, IN p_new_email VARCHAR(100))
BEGIN
    DECLARE email_count INT;

    -- Check if email already exists for other users
    SELECT COUNT(*) INTO email_count FROM users WHERE email = p_new_email AND user_id != p_user_id;

    IF email_count > 0 THEN
        SELECT 'Email already exists' as message;
    ELSE
        UPDATE users SET email = p_new_email WHERE user_id = p_user_id;
        SELECT 'Email updated successfully' as message;
    END IF;
END //

-- Procedure to update user phone number with validation
CREATE PROCEDURE updateUserPhone(IN p_user_id INT, IN p_new_phone VARCHAR(15))
BEGIN
    DECLARE phone_count INT;

    -- Check if phone number already exists for other users
    SELECT COUNT(*) INTO phone_count FROM users WHERE phone_number = p_new_phone AND user_id != p_user_id;

    IF phone_count > 0 THEN
        SELECT 'Phone number already exists' as message;
    ELSE
        UPDATE users SET phone_number = p_new_phone WHERE user_id = p_user_id;
        SELECT 'Phone number updated successfully' as message;
    END IF;
END //

-- Procedure to update user password
CREATE PROCEDURE updateUserPassword(IN p_user_id INT, IN p_new_password VARCHAR(255))
BEGIN
    UPDATE users SET password = p_new_password WHERE user_id = p_user_id;
    SELECT 'Password updated successfully' as message;
END //

DELIMITER ;

--Triggered
DELIMITER $$

CREATE TRIGGER check_movie_duration
BEFORE INSERT ON movies
FOR EACH ROW
BEGIN
    DECLARE hours INT DEFAULT 0;
    DECLARE minutes INT DEFAULT 0;
    DECLARE total_minutes INT;

    -- Extract hours (everything before 'H')
    SET hours = CAST(SUBSTRING_INDEX(NEW.duration, 'H', 1) AS UNSIGNED);

    -- Extract minutes (everything after 'H', remove 'M')
    SET minutes = CAST(REPLACE(SUBSTRING_INDEX(NEW.duration, 'H', -1), 'M', '') AS UNSIGNED);

    -- Calculate total minutes
    SET total_minutes = (hours * 60) + minutes;

    -- Validate
    IF total_minutes > 180 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Movie duration cannot exceed 3 hours';
    END IF;
END$$

DELIMITER ;
