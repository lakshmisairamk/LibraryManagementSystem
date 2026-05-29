-- ============================================================
--  Library Management System - MySQL Setup Script
-- ============================================================

-- 1. Create and select the database
CREATE DATABASE IF NOT EXISTS librarydb;
USE librarydb;

-- 2. Members table
CREATE TABLE IF NOT EXISTS members (
    member_id   INT          NOT NULL PRIMARY KEY,
    member_name VARCHAR(100) NOT NULL,
    doj         DATE         NOT NULL
);

-- 3. Books table
CREATE TABLE IF NOT EXISTS books (
    isbn_code        VARCHAR(50)   NOT NULL PRIMARY KEY,
    book_name        VARCHAR(100)  NOT NULL,
    book_desc        VARCHAR(1000),
    author_name      VARCHAR(100),
    subject_name     VARCHAR(100),
    units_available  INT           NOT NULL DEFAULT 0
);

-- 4. Member-Book issue/return record
CREATE TABLE IF NOT EXISTS member_book_record (
    rec_id      INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id   INT          NOT NULL,
    isbn_code   VARCHAR(50)  NOT NULL,
    doi         DATE         NOT NULL,      -- date of issue
    dor         DATE,                       -- date of return (NULL = not yet returned)
    FOREIGN KEY (member_id) REFERENCES members(member_id),
    FOREIGN KEY (isbn_code) REFERENCES books(isbn_code)
);

-- ============================================================
--  Optional: Sample data to test quickly
-- ============================================================
INSERT IGNORE INTO members VALUES (1, 'Alice Johnson', CURDATE());
INSERT IGNORE INTO members VALUES (2, 'Bob Smith',     CURDATE());

INSERT IGNORE INTO books VALUES ('ISBN001', 'Core Java',     'Java programming guide', 'Cay Horstmann', 'Programming', 3);
INSERT IGNORE INTO books VALUES ('ISBN002', 'Data Structures','DSA with Java',          'Robert Lafore',  'CS Fundamentals', 2);
