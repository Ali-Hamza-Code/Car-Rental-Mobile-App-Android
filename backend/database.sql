-- Car Rental Company Database Schema
-- Create and use database

CREATE DATABASE IF NOT EXISTS car_rental_db;

USE car_rental_db;

-- Users table (customers, employees, managers)
CREATE TABLE IF NOT EXISTS users (

    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role ENUM('customer', 'employee', 'manager') NOT NULL DEFAULT 'customer',
    profile_image VARCHAR(255),
    wallet_balance DECIMAL(10, 2) DEFAULT 0.00,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Car types table
CREATE TABLE IF NOT EXISTS car_types (

    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

-- Cars table
CREATE TABLE IF NOT EXISTS cars (

    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type_id INT NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    color VARCHAR(30),
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    daily_price DECIMAL(10, 2) NOT NULL,
    image_url VARCHAR(255),
    description TEXT,
    seats INT DEFAULT 5,
    fuel_type ENUM('petrol', 'diesel', 'electric', 'hybrid') DEFAULT 'petrol',
    transmission ENUM('automatic', 'manual') DEFAULT 'automatic',
    is_available TINYINT(1) DEFAULT 1,
    is_featured TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (type_id) REFERENCES car_types(id)
);

-- Locations table (for pickup/dropoff)
CREATE TABLE IF NOT EXISTS locations (

    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    is_active TINYINT(1) DEFAULT 1
);

-- Bookings table
CREATE TABLE IF NOT EXISTS bookings (

    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    car_id INT NOT NULL,
    employee_id INT,
    pickup_location_id INT NOT NULL,
    dropoff_location_id INT NOT NULL,
    pickup_date DATE NOT NULL,
    pickup_time TIME NOT NULL,
    dropoff_date DATE NOT NULL,
    dropoff_time TIME NOT NULL,
    total_days INT NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    status ENUM('pending', 'confirmed', 'in_progress', 'completed', 'cancelled') DEFAULT 'pending',
    payment_status ENUM('unpaid', 'paid', 'refunded') DEFAULT 'unpaid',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (car_id) REFERENCES cars(id),
    FOREIGN KEY (employee_id) REFERENCES users(id),
    FOREIGN KEY (pickup_location_id) REFERENCES locations(id),
    FOREIGN KEY (dropoff_location_id) REFERENCES locations(id)
);

-- Wallet transactions table
CREATE TABLE IF NOT EXISTS wallet_transactions (

    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    type ENUM('topup', 'payment', 'refund') NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    booking_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (

    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50),
    is_read TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Insert default car types
INSERT INTO car_types (name, description) VALUES
('SUV', 'Sport Utility Vehicle - spacious and powerful'),
('Sedan', 'Classic four-door car - comfortable and efficient'),
('Hatch-Back', 'Compact car with rear door - practical and economical'),
('Luxury', 'Premium vehicles with high-end features'),
('Van', 'Large capacity vehicle for groups');

-- Insert default locations in Ramallah
INSERT INTO locations (name, address, latitude, longitude) VALUES
('Main Office', 'Al-Masyoun, Ramallah', 31.9038, 35.2034),
('City Center', 'Al-Manara Square, Ramallah', 31.9022, 35.2040),
('Industrial Zone', 'Beitunia Industrial Zone', 31.8894, 35.1762),
('Al-Bireh Branch', 'Al-Bireh Center', 31.9117, 35.2183),
('Airport Pickup', 'Queen Alia International Airport', 31.7225, 35.9932);

-- Insert a default manager account (password: admin123)
INSERT INTO users (email, password, full_name, phone, role, wallet_balance) VALUES
('admin@carrental.com', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin Manager', '+970599000001', 'manager', 0.00);

-- Insert sample employee (password: employee123)
INSERT INTO users (email, password, full_name, phone, role, wallet_balance) VALUES
('employee@carrental.com', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'John Employee', '+970599000002', 'employee', 0.00);

-- Insert sample customer (password: customer123)
INSERT INTO users (email, password, full_name, phone, role, wallet_balance) VALUES
('customer@carrental.com', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Jane Customer', '+970599000003', 'customer', 500.00);

-- Insert sample cars
INSERT INTO cars (name, type_id, brand, model, year, color, license_plate, daily_price, seats, fuel_type, transmission, is_available, is_featured, description) VALUES
('Toyota RAV4 2024', 1, 'Toyota', 'RAV4', 2024, 'White', 'RAM-1234', 150.00, 5, 'hybrid', 'automatic', 1, 1, 'Spacious SUV perfect for family trips'),
('Honda CR-V', 1, 'Honda', 'CR-V', 2023, 'Black', 'RAM-1235', 140.00, 5, 'petrol', 'automatic', 1, 1, 'Reliable and comfortable SUV'),
('Toyota Camry', 2, 'Toyota', 'Camry', 2024, 'Silver', 'RAM-2234', 100.00, 5, 'petrol', 'automatic', 1, 1, 'Elegant sedan for business travel'),
('Honda Accord', 2, 'Honda', 'Accord', 2023, 'Blue', 'RAM-2235', 95.00, 5, 'petrol', 'automatic', 1, 0, 'Smooth ride with excellent fuel economy'),
('Hyundai Elantra', 2, 'Hyundai', 'Elantra', 2024, 'Red', 'RAM-2236', 80.00, 5, 'petrol', 'automatic', 1, 0, 'Modern sedan with latest tech'),
('Volkswagen Golf', 3, 'Volkswagen', 'Golf', 2023, 'Gray', 'RAM-3234', 70.00, 5, 'petrol', 'manual', 1, 1, 'Fun to drive hatchback'),
('Honda Civic Hatch', 3, 'Honda', 'Civic', 2024, 'White', 'RAM-3235', 75.00, 5, 'petrol', 'automatic', 1, 0, 'Sporty and practical'),
('BMW 5 Series', 4, 'BMW', 'Series 5', 2024, 'Black', 'RAM-4234', 250.00, 5, 'petrol', 'automatic', 1, 1, 'Luxury sedan with premium features'),
('Mercedes E-Class', 4, 'Mercedes', 'E-Class', 2023, 'Silver', 'RAM-4235', 280.00, 5, 'diesel', 'automatic', 1, 1, 'Executive class comfort'),
('Toyota Hiace', 5, 'Toyota', 'Hiace', 2022, 'White', 'RAM-5234', 200.00, 12, 'diesel', 'manual', 1, 0, 'Perfect for group travel');
