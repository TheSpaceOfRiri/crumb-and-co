-- Crumb & Co. — MySQL schema
-- The application also creates these tables automatically on first run
-- (spring.jpa.hibernate.ddl-auto=update). This file is provided for manual
-- setup and review. Run it in MySQL / XAMPP phpMyAdmin if you prefer to
-- create the database yourself.

CREATE DATABASE IF NOT EXISTS crumb_and_co
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crumb_and_co;

CREATE TABLE IF NOT EXISTS products (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(120) NOT NULL,
    category      VARCHAR(30)  NOT NULL,
    description   VARCHAR(300) NOT NULL,
    price_taka    INT          NOT NULL,
    image_url     VARCHAR(200) NOT NULL,
    availability  VARCHAR(20)  NOT NULL,
    featured      BIT(1)       NOT NULL DEFAULT 0,
    sort_order    INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS contact_messages (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    phone      VARCHAR(30)  NULL,
    subject    VARCHAR(150) NOT NULL,
    message    VARCHAR(2000) NOT NULL,
    status     VARCHAR(20)  NOT NULL DEFAULT 'NEW',
    created_at DATETIME     NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;
