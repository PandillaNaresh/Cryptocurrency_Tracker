-- ============================================================
-- Cryptocurrency Tracker - MySQL Database Schema
-- ============================================================
-- Run this script once in MySQL Workbench or MySQL CLI:
--   SOURCE database/schema.sql;
--
-- Note: Spring Boot JPA (spring.jpa.hibernate.ddl-auto=update)
-- can also create/update these tables automatically once the
-- database exists.
-- ============================================================

CREATE DATABASE IF NOT EXISTS crypto_tracker;
USE crypto_tracker;

-- ------------------------------------------------------------
-- Table 1: watchlist
-- Stores the user's favorite / starred cryptocurrencies
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS watchlist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coin_id VARCHAR(100) NOT NULL UNIQUE,
    symbol VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    note VARCHAR(255) DEFAULT '',
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table 2: price_alerts
-- Stores user-created target price alerts (ABOVE / BELOW)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS price_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coin_id VARCHAR(100) NOT NULL,
    coin_name VARCHAR(100) NOT NULL,
    symbol VARCHAR(20) NOT NULL,
    target_price DOUBLE NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'usd',
    alert_type VARCHAR(10) NOT NULL,        -- 'ABOVE' or 'BELOW'
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Optional starter sample data (uncomment if you want rows)
-- ------------------------------------------------------------
-- INSERT IGNORE INTO watchlist (coin_id, symbol, name, note)
-- VALUES
--     ('bitcoin', 'btc', 'Bitcoin', 'Long-term tracking'),
--     ('ethereum', 'eth', 'Ethereum', 'Smart contract leader');
