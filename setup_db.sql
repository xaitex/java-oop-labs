-- Одноразове налаштування MySQL для практичної роботи №12 (виконати від імені root):
--   mysql -u root -p < setup_db.sql
CREATE DATABASE IF NOT EXISTS library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'lab12'@'localhost' IDENTIFIED BY 'Lab12_LFfL6USBPIRjun';
GRANT ALL PRIVILEGES ON library_db.* TO 'lab12'@'localhost';
FLUSH PRIVILEGES;
USE library_db;
SOURCE schema.sql;
