-- CampusDance Database Schema
-- Run this SQL in MySQL to create database and tables

CREATE DATABASE IF NOT EXISTS campus_dance DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_dance;

-- Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(64),
    avatar_url VARCHAR(255),
    role ENUM('user', 'admin') DEFAULT 'user',
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT DEFAULT 1,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Courses table
CREATE TABLE courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    dance_style ENUM('hiphop', 'jazz', 'breaking', 'popping', 'locking', 'urban') NOT NULL,
    instructor VARCHAR(64) NOT NULL,
    location VARCHAR(128) NOT NULL,
    course_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration INT DEFAULT 90,
    capacity INT DEFAULT 20,
    booked_count INT DEFAULT 0,
    status ENUM('upcoming', 'ongoing', 'ended', 'cancelled') DEFAULT 'upcoming',
    description TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_dance_style (dance_style),
    INDEX idx_course_date (course_date),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bookings table
CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_no VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status ENUM('upcoming', 'completed', 'cancelled', 'absent') DEFAULT 'upcoming',
    booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cancelled_at TIMESTAMP NULL,
    attended_at TIMESTAMP NULL,
    review_content TEXT,
    review_rating TINYINT,
    reviewed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_course_id (course_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Operation logs table
CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    operation_type VARCHAR(64) NOT NULL,
    operation_desc VARCHAR(255),
    request_method VARCHAR(10),
    request_url VARCHAR(255),
    request_params TEXT,
    ip_address VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert admin and test user (password: 123456)
INSERT INTO users (id, username, password, nickname, role, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'Admin', 'admin', 1),
(2, 'user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'User', 'user', 1);

-- Insert sample courses
INSERT INTO courses (name, dance_style, instructor, location, course_date, start_time, end_time, capacity, description, created_by) VALUES
('Hip-hop Basic', 'hiphop', 'Teacher A', 'Room 1', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '19:00:00', '20:30:00', 20, 'Hip-hop basics', 1),
('Jazz Intro', 'jazz', 'Teacher B', 'Room 2', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00', '15:30:00', 15, 'Jazz basics', 1);
