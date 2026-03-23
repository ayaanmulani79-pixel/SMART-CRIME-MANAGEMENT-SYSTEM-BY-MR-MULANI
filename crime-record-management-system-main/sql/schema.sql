-- Crime Record Management System Database Schema
-- MySQL Database Setup

CREATE DATABASE IF NOT EXISTS crms_db;
USE crms_db;

-- Users table for authentication
DROP TABLE IF EXISTS crime_records;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(20) DEFAULT 'OFFICER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Crime Records table
CREATE TABLE crime_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fir_number VARCHAR(20) NOT NULL UNIQUE,
    crime_type VARCHAR(50) NOT NULL,
    description TEXT,
    victim_name VARCHAR(100),
    victim_contact VARCHAR(50),
    suspect_name VARCHAR(100),
    suspect_description TEXT,
    location VARCHAR(200),
    crime_date DATE,
    status VARCHAR(30) DEFAULT 'REGISTERED',
    severity VARCHAR(20) DEFAULT 'MEDIUM',
    officer_name VARCHAR(100),
    reported_by VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
