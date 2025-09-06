-- Create database
CREATE DATABASE ticket_booking;

\c ticket_booking;

-- Users table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(10) CHECK (role IN ('user','admin')) DEFAULT 'user'
);

-- Movies table
CREATE TABLE movies (
    movie_id SERIAL PRIMARY KEY,
    movie_name VARCHAR(100) NOT NULL,
    movie_type VARCHAR(10) CHECK (movie_type IN ('2D','3D','IMAX')) NOT NULL,
    duration VARCHAR(20) NOT NULL,  -- Format: 'HH:MM'
    language VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL
);

-- Events table
CREATE TABLE events (
    event_id SERIAL PRIMARY KEY,
    event_name VARCHAR(100) NOT NULL,
    event_type VARCHAR(20) CHECK (event_type IN ('concert','sports','music','festival')) NOT NULL,
    location VARCHAR(100) NOT NULL,
    event_date DATE NOT NULL,
    event_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL
);

-- Tickets table
CREATE TABLE tickets (
    ticket_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(10) CHECK (category IN ('movie','event')) NOT NULL,
    ref_id INT NOT NULL, -- movie_id or event_id
    seat_no VARCHAR(10) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    payment_mode VARCHAR(10) CHECK (payment_mode IN ('UPI','Card')) NOT NULL,
    booking_time TIMESTAMP NOT NULL,
    status VARCHAR(10) CHECK (status IN ('confirmed','cancelled')) DEFAULT 'confirmed',
    FOREIGN KEY (user_id) REFERENCES users(user_id)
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
VALUES ('Admin', 'admin@ticket.com', 'admin123', 'admin');


