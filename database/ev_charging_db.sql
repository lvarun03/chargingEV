-- =====================================================================
-- EV Charging Station Management System - MySQL 8 Database Script
-- Database: ev_charging_db
-- Run in MySQL Workbench before starting the Spring Boot app
-- (Optional: Spring Boot DataInitializer also auto-seeds empty tables!)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS ev_charging_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ev_charging_db;

-- Disable FK checks temporarily for clean re-import
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS charging_sessions;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS chargers;
DROP TABLE IF EXISTS charging_stations;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. USERS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    enabled BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 2. CHARGING STATIONS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE charging_stations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    station_code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state VARCHAR(80) NOT NULL,
    charger_type VARCHAR(30) NOT NULL,
    charging_capacity_kw DECIMAL(7,2) NOT NULL,
    price_per_kwh DECIMAL(7,2) NOT NULL,
    total_chargers INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    opening_hours VARCHAR(60) DEFAULT '24/7',
    amenities VARCHAR(255) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_station_code (station_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 3. CHARGERS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE chargers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    station_id BIGINT NOT NULL,
    charger_code VARCHAR(30) NOT NULL,
    charger_name VARCHAR(80) NOT NULL,
    charger_type VARCHAR(20) NOT NULL,
    connector_type VARCHAR(40) NOT NULL,
    power_capacity_kw DECIMAL(7,2) NOT NULL,
    price_per_kwh DECIMAL(7,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_charger_code (charger_code),
    CONSTRAINT fk_chargers_station FOREIGN KEY (station_id) REFERENCES charging_stations (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 4. BOOKINGS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_code VARCHAR(35) NOT NULL,
    user_id BIGINT NOT NULL,
    station_id BIGINT NOT NULL,
    charger_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    time_slot VARCHAR(30) NOT NULL,
    estimated_duration_minutes INT NOT NULL DEFAULT 60,
    vehicle_number VARCHAR(30) DEFAULT NULL,
    vehicle_model VARCHAR(80) DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    notes VARCHAR(255) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_booking_code (booking_code),
    KEY idx_booking_slot (charger_id, booking_date, time_slot, status),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_station FOREIGN KEY (station_id) REFERENCES charging_stations (id),
    CONSTRAINT fk_bookings_charger FOREIGN KEY (charger_id) REFERENCES chargers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 5. CHARGING SESSIONS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE charging_sessions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    session_code VARCHAR(35) NOT NULL,
    booking_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    station_id BIGINT NOT NULL,
    charger_id BIGINT NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) DEFAULT NULL,
    power_capacity_kw DECIMAL(7,2) NOT NULL,
    price_per_kwh DECIMAL(7,2) NOT NULL,
    battery_capacity_kwh DECIMAL(7,2) NOT NULL,
    initial_soc_percent DECIMAL(5,2) NOT NULL,
    current_soc_percent DECIMAL(5,2) NOT NULL,
    simulated_duration_seconds BIGINT NOT NULL DEFAULT 0,
    energy_consumed_kwh DECIMAL(10,4) NOT NULL DEFAULT 0.0000,
    total_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    speed_multiplier INT NOT NULL DEFAULT 60,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_session_code (session_code),
    UNIQUE KEY uk_session_booking (booking_id),
    CONSTRAINT fk_sessions_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_sessions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_sessions_station FOREIGN KEY (station_id) REFERENCES charging_stations (id),
    CONSTRAINT fk_sessions_charger FOREIGN KEY (charger_id) REFERENCES chargers (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 6. PAYMENTS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    invoice_code VARCHAR(35) NOT NULL,
    receipt_code VARCHAR(35) DEFAULT NULL,
    session_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    booking_id BIGINT NOT NULL,
    energy_consumed_kwh DECIMAL(10,4) NOT NULL,
    price_per_kwh DECIMAL(7,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(20) DEFAULT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transaction_ref VARCHAR(60) DEFAULT NULL,
    paid_at DATETIME(6) DEFAULT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_invoice_code (invoice_code),
    UNIQUE KEY uk_receipt_code (receipt_code),
    UNIQUE KEY uk_payment_session (session_id),
    CONSTRAINT fk_payments_session FOREIGN KEY (session_id) REFERENCES charging_sessions (id),
    CONSTRAINT fk_payments_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- SAMPLE CHARGING STATIONS (10 Indian Cities)
-- NOTE: User accounts (with live BCrypt hashes), sample bookings,
-- charging sessions, and payments are automatically seeded on first
-- Spring Boot startup by DataInitializer.java so credentials always work!
-- ---------------------------------------------------------------------
INSERT INTO charging_stations
    (station_code, name, address, city, state, charger_type, charging_capacity_kw, price_per_kwh, total_chargers, status, opening_hours, amenities, description, created_at, updated_at)
VALUES
    ('STN-BLR-01', 'VoltHub Indiranagar Fast Charge', '100 Feet Road, Indiranagar, Near Metro Station', 'Bengaluru', 'Karnataka', 'DC_FAST', 60.00, 14.50, 4, 'ACTIVE', '24/7', 'Cafe, Restrooms, Wi-Fi, Waiting Lounge', 'Premier DC fast charging hub in East Bengaluru with shaded bays.', NOW(), NOW()),
    ('STN-MUM-01', 'GreenGrid BKC Mobility Hub', 'G Block, Bandra Kurla Complex, Near Jio Garden', 'Mumbai', 'Maharashtra', 'DC_FAST', 120.00, 16.00, 3, 'ACTIVE', '24/7', 'Valet Parking, Lounge, Coffee Bar, Security', 'Ultra-fast charging destination serving Mumbai BKC.', NOW(), NOW()),
    ('STN-DEL-01', 'EcoCharge Connaught Plaza', 'Outer Circle, Block M, Connaught Place', 'New Delhi', 'Delhi', 'DC_FAST', 60.00, 13.50, 4, 'ACTIVE', '06:00 - 23:00', 'Shopping Access, Restrooms, CCTV', 'Central Delhi fast charging hub for city commuters.', NOW(), NOW()),
    ('STN-HYD-01', 'ChargePoint HITEC City', 'Cyber Towers Road, Madhapur, HITEC City', 'Hyderabad', 'Telangana', 'DC_FAST', 50.00, 13.00, 3, 'ACTIVE', '24/7', 'Tech Park Access, Food Court, Wi-Fi', 'High-reliability EV station for Hyderabad IT corridor.', NOW(), NOW()),
    ('STN-CHN-01', 'SunVolt OMR Express Station', 'Old Mahabalipuram Road, Thoraipakkam', 'Chennai', 'Tamil Nadu', 'AC', 22.00, 11.50, 3, 'ACTIVE', '24/7', 'Solar Canopy, Restrooms, Refreshments', 'Solar-assisted charging hub along Chennai OMR.', NOW(), NOW()),
    ('STN-PUN-01', 'AmpUp Hinjewadi Phase 2', 'Infotech Park Main Road, Hinjewadi', 'Pune', 'Maharashtra', 'AC', 22.00, 11.00, 3, 'ACTIVE', '24/7', 'Covered Parking, Cafeteria, 24x7 Security', 'Convenient workplace EV charging center in Pune.', NOW(), NOW()),
    ('STN-KOL-01', 'EastVolt Salt Lake Sector V', 'EP Block, Sector V, Bidhannagar', 'Kolkata', 'West Bengal', 'AC', 22.00, 10.50, 3, 'ACTIVE', '07:00 - 22:00', 'Lounge, Parking, Drinking Water', 'Reliable AC and DC charging in Kolkata Salt Lake.', NOW(), NOW()),
    ('STN-AMD-01', 'Sabarmati GreenCharge Hub', 'SG Highway, Bodakdev, Near Rajpath Club', 'Ahmedabad', 'Gujarat', 'DC_FAST', 60.00, 12.00, 3, 'ACTIVE', '24/7', 'Drive-In Cafe, Air Pump, Restrooms, Wi-Fi', 'Spacious highway-side EV hub with rapid DC chargers.', NOW(), NOW()),
    ('STN-JPR-01', 'PinkCity Charge Lounge', 'MI Road, Near Panch Batti Circle', 'Jaipur', 'Rajasthan', 'DC_FAST', 50.00, 12.50, 3, 'ACTIVE', '06:00 - 23:30', 'AC Waiting Room, Tourist Info, Tea Bar', 'Heritage city EV station supporting local & tourist EVs.', NOW(), NOW()),
    ('STN-KOC-01', 'Backwater Volt Edappally', 'NH-66 Bypass, Near Lulu Mall, Edappally', 'Kochi', 'Kerala', 'DC_FAST', 60.00, 13.00, 3, 'ACTIVE', '24/7', 'Mall Access, EV Lounge, Restrooms', 'Clean green-energy EV charging hub in Kochi.', NOW(), NOW());

-- Sample Chargers (32 bays across the 10 stations)
INSERT INTO chargers (station_id, charger_code, charger_name, charger_type, connector_type, power_capacity_kw, price_per_kwh, status, created_at, updated_at)
VALUES
    (1, 'BLR01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 60.00, 14.50, 'AVAILABLE', NOW(), NOW()),
    (1, 'BLR01-DC2', 'Bay D2', 'DC_FAST', 'CCS2', 120.00, 16.50, 'AVAILABLE', NOW(), NOW()),
    (1, 'BLR01-AC1', 'Bay A1', 'AC', 'Type 2', 7.40, 10.50, 'AVAILABLE', NOW(), NOW()),
    (1, 'BLR01-AC2', 'Bay A2', 'AC', 'Type 2', 22.00, 12.00, 'AVAILABLE', NOW(), NOW()),
    (2, 'MUM01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 120.00, 16.00, 'AVAILABLE', NOW(), NOW()),
    (2, 'MUM01-DC2', 'Bay D2', 'DC_FAST', 'CCS2', 60.00, 14.50, 'AVAILABLE', NOW(), NOW()),
    (2, 'MUM01-AC1', 'Bay A1', 'AC', 'Type 2', 22.00, 12.50, 'AVAILABLE', NOW(), NOW()),
    (3, 'DEL01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 60.00, 13.50, 'AVAILABLE', NOW(), NOW()),
    (3, 'DEL01-DC2', 'Bay D2', 'DC_FAST', 'Bharat DC-001', 30.00, 12.50, 'AVAILABLE', NOW(), NOW()),
    (3, 'DEL01-AC1', 'Bay A1', 'AC', 'Type 2', 7.40, 9.50, 'AVAILABLE', NOW(), NOW()),
    (3, 'DEL01-AC2', 'Bay A2', 'AC', 'Type 2', 7.40, 9.50, 'AVAILABLE', NOW(), NOW()),
    (4, 'HYD01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 50.00, 13.00, 'AVAILABLE', NOW(), NOW()),
    (4, 'HYD01-AC1', 'Bay A1', 'AC', 'Type 2', 11.00, 10.00, 'AVAILABLE', NOW(), NOW()),
    (4, 'HYD01-AC2', 'Bay A2', 'AC', 'Type 2', 22.00, 11.50, 'AVAILABLE', NOW(), NOW()),
    (5, 'CHN01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 60.00, 14.00, 'AVAILABLE', NOW(), NOW()),
    (5, 'CHN01-AC1', 'Bay A1', 'AC', 'Type 2', 22.00, 11.50, 'AVAILABLE', NOW(), NOW()),
    (5, 'CHN01-AC2', 'Bay A2', 'AC', 'Type 2', 7.40, 9.50, 'AVAILABLE', NOW(), NOW()),
    (6, 'PUN01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 50.00, 13.50, 'AVAILABLE', NOW(), NOW()),
    (6, 'PUN01-AC1', 'Bay A1', 'AC', 'Type 2', 22.00, 11.00, 'AVAILABLE', NOW(), NOW()),
    (6, 'PUN01-AC2', 'Bay A2', 'AC', 'Type 2', 7.40, 9.00, 'AVAILABLE', NOW(), NOW()),
    (7, 'KOL01-AC1', 'Bay A1', 'AC', 'Type 2', 7.40, 9.50, 'AVAILABLE', NOW(), NOW()),
    (7, 'KOL01-AC2', 'Bay A2', 'AC', 'Type 2', 22.00, 10.50, 'AVAILABLE', NOW(), NOW()),
    (7, 'KOL01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 30.00, 12.50, 'AVAILABLE', NOW(), NOW()),
    (8, 'AMD01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 60.00, 12.00, 'AVAILABLE', NOW(), NOW()),
    (8, 'AMD01-DC2', 'Bay D2', 'DC_FAST', 'CCS2', 60.00, 12.00, 'AVAILABLE', NOW(), NOW()),
    (8, 'AMD01-AC1', 'Bay A1', 'AC', 'Type 2', 7.40, 9.00, 'AVAILABLE', NOW(), NOW()),
    (9, 'JPR01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 50.00, 12.50, 'AVAILABLE', NOW(), NOW()),
    (9, 'JPR01-AC1', 'Bay A1', 'AC', 'Type 2', 11.00, 10.00, 'AVAILABLE', NOW(), NOW()),
    (9, 'JPR01-AC2', 'Bay A2', 'AC', 'Type 2', 7.40, 9.00, 'AVAILABLE', NOW(), NOW()),
    (10, 'KOC01-DC1', 'Bay D1', 'DC_FAST', 'CCS2', 60.00, 13.00, 'AVAILABLE', NOW(), NOW()),
    (10, 'KOC01-AC1', 'Bay A1', 'AC', 'Type 2', 22.00, 11.00, 'AVAILABLE', NOW(), NOW()),
    (10, 'KOC01-AC2', 'Bay A2', 'AC', 'Type 2', 7.40, 9.50, 'AVAILABLE', NOW(), NOW());
