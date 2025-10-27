-- RENTAMOTO Database Schema
-- MySQL Database Setup Script

-- Create database
CREATE DATABASE IF NOT EXISTS rentamoto;
USE rentamoto;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS rentals;
DROP TABLE IF EXISTS bikes;
DROP TABLE IF EXISTS users;

-- Create users table
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role ENUM('admin', 'user') DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create bikes table
CREATE TABLE bikes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    model VARCHAR(100) NOT NULL,
    rate_per_hour DECIMAL(10, 2) NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    maintenance_status ENUM('good', 'needs_service', 'under_maintenance') DEFAULT 'good',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create rentals table
CREATE TABLE rentals (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    bike_id INT NOT NULL,
    hours INT NOT NULL,
    total_cost DECIMAL(10, 2) NOT NULL,
    status ENUM('active', 'completed') DEFAULT 'active',
    rental_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    return_date TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (bike_id) REFERENCES bikes(id) ON DELETE CASCADE
);

-- Insert sample admin user
-- Username: admin, Password: admin123
INSERT INTO users (username, password, name, role) VALUES
('admin', 'admin123', 'System Administrator', 'admin');

-- Insert sample regular users
INSERT INTO users (username, password, name, role) VALUES
('john_doe', 'pass123', 'John Doe', 'user'),
('jane_smith', 'pass123', 'Jane Smith', 'user'),
('mike_wilson', 'pass123', 'Mike Wilson', 'user');

-- Insert sample Indian market scooters
INSERT INTO bikes (model, rate_per_hour, available, maintenance_status) VALUES
('Honda Activa 6G', 12.00, TRUE, 'good'),
('Honda Activa 125', 14.00, TRUE, 'good'),
('Yamaha Fascino 125', 13.50, TRUE, 'good'),
('Yamaha Fascino 125 Fi', 15.00, TRUE, 'good'),
('TVS Jupiter Classic', 11.50, TRUE, 'good'),
('TVS Jupiter 125', 13.00, TRUE, 'good'),
('Honda Dio', 10.50, TRUE, 'good'),
('Suzuki Access 125', 12.50, TRUE, 'good'),
('Hero Pleasure Plus', 10.00, TRUE, 'good'),
('Bajaj Chetak Electric', 18.00, TRUE, 'good');

-- Insert sample rentals (for testing reports)
INSERT INTO rentals (user_id, bike_id, hours, total_cost, status, rental_date, return_date) VALUES
(2, 1, 3, 25.50, 'completed', '2025-10-01 10:00:00', '2025-10-01 13:00:00'),
(3, 2, 2, 20.00, 'completed', '2025-10-02 14:00:00', '2025-10-02 16:00:00'),
(4, 3, 4, 30.00, 'completed', '2025-10-03 09:00:00', '2025-10-03 13:00:00'),
(2, 4, 5, 75.00, 'completed', '2025-10-04 11:00:00', '2025-10-04 16:00:00'),
(3, 1, 2, 17.00, 'completed', '2025-10-05 15:00:00', '2025-10-05 17:00:00');

-- Display success message
SELECT 'Database setup completed successfully!' AS Status;

-- Show table counts
SELECT 'Users' AS Table_Name, COUNT(*) AS Count FROM users
UNION ALL
SELECT 'Bikes' AS Table_Name, COUNT(*) AS Count FROM bikes
UNION ALL
SELECT 'Rentals' AS Table_Name, COUNT(*) AS Count FROM rentals;
