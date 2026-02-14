-- Parking Management System Database Schema
-- Drop existing tables if they exist
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS fines;
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS parking_spots;
DROP TABLE IF EXISTS fine_schemes;

-- Parking Spots Table
CREATE TABLE parking_spots (
    spot_id VARCHAR(20) PRIMARY KEY,
    floor_number INT NOT NULL,
    row_number INT NOT NULL,
    spot_number INT NOT NULL,
    spot_type VARCHAR(20) NOT NULL,
    hourly_rate DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    current_vehicle VARCHAR(20),
    CONSTRAINT chk_spot_type CHECK (spot_type IN ('COMPACT', 'REGULAR', 'HANDICAPPED', 'RESERVED')),
    CONSTRAINT chk_status CHECK (status IN ('AVAILABLE', 'OCCUPIED'))
);

-- Vehicles Table
CREATE TABLE vehicles (
    license_plate VARCHAR(20) PRIMARY KEY,
    vehicle_type VARCHAR(20) NOT NULL,
    entry_time TIMESTAMP,
    exit_time TIMESTAMP,
    spot_id VARCHAR(20),
    is_currently_parked BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (spot_id) REFERENCES parking_spots(spot_id) ON DELETE SET NULL,
    CONSTRAINT chk_vehicle_type CHECK (vehicle_type IN ('MOTORCYCLE', 'CAR', 'SUV', 'HANDICAPPED'))
);

-- Tickets Table
CREATE TABLE tickets (
    ticket_id VARCHAR(50) PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL,
    spot_id VARCHAR(20) NOT NULL,
    entry_time TIMESTAMP NOT NULL,
    FOREIGN KEY (license_plate) REFERENCES vehicles(license_plate) ON DELETE CASCADE,
    FOREIGN KEY (spot_id) REFERENCES parking_spots(spot_id) ON DELETE CASCADE
);

-- Fines Table
CREATE TABLE fines (
    fine_id INTEGER PRIMARY KEY AUTOINCREMENT,
    license_plate VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    is_paid BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paid_date TIMESTAMP NULL,
    FOREIGN KEY (license_plate) REFERENCES vehicles(license_plate) ON DELETE CASCADE
);

-- Payments Table
CREATE TABLE payments (
    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
    license_plate VARCHAR(20) NOT NULL,
    parking_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
    fine_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (license_plate) REFERENCES vehicles(license_plate) ON DELETE CASCADE,
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH', 'CARD'))
);

-- Fine Schemes Configuration Table
CREATE TABLE fine_schemes (
    id INT PRIMARY KEY DEFAULT 1,
    current_scheme VARCHAR(20) NOT NULL DEFAULT 'FIXED',
    CONSTRAINT chk_fine_scheme CHECK (current_scheme IN ('FIXED', 'PROGRESSIVE', 'HOURLY')),
    CONSTRAINT single_row CHECK (id = 1)
);

-- Insert default fine scheme
INSERT INTO fine_schemes (id, current_scheme) VALUES (1, 'FIXED');

-- Insert sample parking spots (5 floors, 10 spots per floor)
-- Floor 1 - Mix of all types
INSERT INTO parking_spots VALUES ('F1-R1-S1', 1, 1, 1, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R1-S2', 1, 1, 2, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R1-S3', 1, 1, 3, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R1-S4', 1, 1, 4, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R1-S5', 1, 1, 5, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R2-S1', 1, 2, 1, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R2-S2', 1, 2, 2, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R2-S3', 1, 2, 3, 'RESERVED', 10.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R2-S4', 1, 2, 4, 'RESERVED', 10.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F1-R2-S5', 1, 2, 5, 'COMPACT', 2.00, 'AVAILABLE', NULL);

-- Floor 2
INSERT INTO parking_spots VALUES ('F2-R1-S1', 2, 1, 1, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R1-S2', 2, 1, 2, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R1-S3', 2, 1, 3, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R1-S4', 2, 1, 4, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R1-S5', 2, 1, 5, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R2-S1', 2, 2, 1, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R2-S2', 2, 2, 2, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R2-S3', 2, 2, 3, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R2-S4', 2, 2, 4, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F2-R2-S5', 2, 2, 5, 'RESERVED', 10.00, 'AVAILABLE', NULL);

-- Floor 3
INSERT INTO parking_spots VALUES ('F3-R1-S1', 3, 1, 1, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R1-S2', 3, 1, 2, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R1-S3', 3, 1, 3, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R1-S4', 3, 1, 4, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R1-S5', 3, 1, 5, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R2-S1', 3, 2, 1, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R2-S2', 3, 2, 2, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R2-S3', 3, 2, 3, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R2-S4', 3, 2, 4, 'RESERVED', 10.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F3-R2-S5', 3, 2, 5, 'RESERVED', 10.00, 'AVAILABLE', NULL);

-- Floor 4
INSERT INTO parking_spots VALUES ('F4-R1-S1', 4, 1, 1, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R1-S2', 4, 1, 2, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R1-S3', 4, 1, 3, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R1-S4', 4, 1, 4, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R1-S5', 4, 1, 5, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R2-S1', 4, 2, 1, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R2-S2', 4, 2, 2, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R2-S3', 4, 2, 3, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R2-S4', 4, 2, 4, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F4-R2-S5', 4, 2, 5, 'RESERVED', 10.00, 'AVAILABLE', NULL);

-- Floor 5
INSERT INTO parking_spots VALUES ('F5-R1-S1', 5, 1, 1, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R1-S2', 5, 1, 2, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R1-S3', 5, 1, 3, 'REGULAR', 5.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R1-S4', 5, 1, 4, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R1-S5', 5, 1, 5, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R2-S1', 5, 2, 1, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R2-S2', 5, 2, 2, 'COMPACT', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R2-S3', 5, 2, 3, 'HANDICAPPED', 2.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R2-S4', 5, 2, 4, 'RESERVED', 10.00, 'AVAILABLE', NULL);
INSERT INTO parking_spots VALUES ('F5-R2-S5', 5, 2, 5, 'RESERVED', 10.00, 'AVAILABLE', NULL);
