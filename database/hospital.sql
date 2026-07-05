-- ================================================================
-- Hospital Management System - Database Schema
-- Run this whole script in MySQL to create the 'hospital' database
-- and all required tables.
-- ================================================================

CREATE DATABASE IF NOT EXISTS hospital;
USE hospital;

-- ---------------------------------------------------------------
-- STAFF / LOGIN TABLES
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS staff;
CREATE TABLE staff (
    staff_id       INT PRIMARY KEY AUTO_INCREMENT,
    name           VARCHAR(100) NOT NULL,
    age            INT,
    gender         VARCHAR(10),
    contact_number VARCHAR(15),
    designation    VARCHAR(50) NOT NULL -- Admin / Receptionist
);

DROP TABLE IF EXISTS login;
CREATE TABLE login (
    login_id  INT PRIMARY KEY AUTO_INCREMENT,
    username  VARCHAR(50) UNIQUE NOT NULL,
    password  VARCHAR(100) NOT NULL,
    role      VARCHAR(20) NOT NULL, -- ADMIN / DOCTOR / RECEPTIONIST
    staff_id  INT,
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE SET NULL
);

-- ---------------------------------------------------------------
-- DOCTOR
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS doctor;
CREATE TABLE doctor (
    doctor_id         INT PRIMARY KEY,
    name              VARCHAR(100) NOT NULL,
    age               INT NOT NULL,
    gender            VARCHAR(10),
    contact_number    VARCHAR(15),
    specialization    VARCHAR(100),
    experience        INT,
    consultation_fee  DECIMAL(10,2),
    available_time    VARCHAR(50)
);

-- ---------------------------------------------------------------
-- PATIENT
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS patient;
CREATE TABLE patient (
    patient_id   INT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    age          INT NOT NULL,
    gender       VARCHAR(10),
    blood_group  VARCHAR(5),
    phone        VARCHAR(15),
    address      VARCHAR(255),
    disease      VARCHAR(255),
    doctor_id    INT,
    FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id) ON DELETE SET NULL
);

-- ---------------------------------------------------------------
-- APPOINTMENT
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS appointment;
CREATE TABLE appointment (
    appointment_id INT PRIMARY KEY,
    patient_id     INT NOT NULL,
    doctor_id      INT NOT NULL,
    date           DATE NOT NULL,
    time           TIME NOT NULL,
    status         VARCHAR(20) DEFAULT 'SCHEDULED', -- SCHEDULED / COMPLETED / CANCELLED
    FOREIGN KEY (patient_id) REFERENCES patient(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctor(doctor_id) ON DELETE CASCADE,
    UNIQUE KEY unique_doctor_slot (doctor_id, date, time)
);

-- ---------------------------------------------------------------
-- MEDICINE
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS medicine;
CREATE TABLE medicine (
    medicine_id  INT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    company      VARCHAR(100),
    price        DECIMAL(10,2) NOT NULL,
    quantity     INT NOT NULL DEFAULT 0,
    expiry_date  DATE
);

-- ---------------------------------------------------------------
-- BILL
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS bill;
CREATE TABLE bill (
    bill_id            INT PRIMARY KEY,
    patient_id         INT NOT NULL,
    consultation_fee   DECIMAL(10,2) DEFAULT 0,
    medicine_charges   DECIMAL(10,2) DEFAULT 0,
    room_charges       DECIMAL(10,2) DEFAULT 0,
    test_charges       DECIMAL(10,2) DEFAULT 0,
    gst_percent        DECIMAL(5,2) DEFAULT 18.00,
    bill_date          DATE NOT NULL,
    status             VARCHAR(20) DEFAULT 'PENDING', -- PENDING / PAID
    FOREIGN KEY (patient_id) REFERENCES patient(patient_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------
-- SAMPLE DATA (optional - useful for quick testing)
-- ---------------------------------------------------------------
INSERT INTO staff (name, age, gender, contact_number, designation) VALUES
('System Admin', 35, 'Male', '9876500001', 'Admin'),
('Anita Sharma', 28, 'Female', '9876500002', 'Receptionist');

INSERT INTO login (username, password, role, staff_id) VALUES
('admin', 'admin123', 'ADMIN', 1),
('reception', 'reception123', 'RECEPTIONIST', 2);

INSERT INTO doctor (doctor_id, name, age, gender, contact_number, specialization, experience, consultation_fee, available_time) VALUES
(1, 'Dr. Rajesh Verma', 45, 'Male', '9876543210', 'Cardiology', 15, 800.00, '09:00 AM - 01:00 PM'),
(2, 'Dr. Priya Nair', 38, 'Female', '9876543211', 'Pediatrics', 10, 600.00, '10:00 AM - 02:00 PM'),
(3, 'Dr. Sameer Khan', 50, 'Male', '9876543212', 'Orthopedics', 20, 900.00, '11:00 AM - 03:00 PM');

INSERT INTO patient (patient_id, name, age, gender, blood_group, phone, address, disease, doctor_id) VALUES
(101, 'Ramesh Gupta', 55, 'Male', 'B+', '9998887771', 'Pune, MH', 'Hypertension', 1),
(102, 'Sunita Rao', 30, 'Female', 'O+', '9998887772', 'Mumbai, MH', 'Fever', 2),
(103, 'Arjun Singh', 42, 'Male', 'A+', '9998887773', 'Nagpur, MH', 'Fracture', 3);

INSERT INTO medicine (medicine_id, name, company, price, quantity, expiry_date) VALUES
(1, 'Paracetamol 500mg', 'Cipla', 20.00, 150, '2027-12-31'),
(2, 'Amoxicillin 250mg', 'Sun Pharma', 45.50, 8, '2026-11-30'),
(3, 'Ibuprofen 400mg', 'GSK', 30.00, 5, '2026-09-15');

INSERT INTO appointment (appointment_id, patient_id, doctor_id, date, time, status) VALUES
(1001, 101, 1, CURDATE(), '10:00:00', 'SCHEDULED'),
(1002, 102, 2, CURDATE(), '11:00:00', 'SCHEDULED');

INSERT INTO bill (bill_id, patient_id, consultation_fee, medicine_charges, room_charges, test_charges, gst_percent, bill_date, status) VALUES
(5001, 101, 800.00, 150.00, 0.00, 500.00, 18.00, CURDATE(), 'PENDING'),
(5002, 102, 600.00, 90.00, 0.00, 0.00, 18.00, CURDATE(), 'PAID');
