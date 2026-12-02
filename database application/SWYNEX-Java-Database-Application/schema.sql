-- =============================================================================
-- SWYNEX Technologies Internship - Task 3
-- Student Management System Database Setup Script (MySQL)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS swynex_student_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE swynex_student_db;

CREATE TABLE IF NOT EXISTS students (
    student_id    VARCHAR(20)  NOT NULL,
    student_name  VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL,
    department    VARCHAR(80)  NOT NULL,
    year_of_study TINYINT      NOT NULL,
    phone_number  VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id),
    CONSTRAINT uq_students_email UNIQUE (email),
    CONSTRAINT chk_students_year CHECK (year_of_study BETWEEN 1 AND 6)
);
