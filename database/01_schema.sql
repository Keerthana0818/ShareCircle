-- ============================================================================
-- ShareCircle - Community Resource Sharing Network
-- MySQL Database Schema (Database: sharecircle)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS sharecircle
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE sharecircle;

-- Drop in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS Reports;
DROP TABLE IF EXISTS Notifications;
DROP TABLE IF EXISTS Reviews;
DROP TABLE IF EXISTS Exchanges;
DROP TABLE IF EXISTS Borrow_Requests;
DROP TABLE IF EXISTS Resources;
DROP TABLE IF EXISTS Categories;
DROP TABLE IF EXISTS Users;

-- 1. Users
CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    location VARCHAR(120) NOT NULL,
    community VARCHAR(120) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    trust_score DECIMAL(4,2) NOT NULL DEFAULT 5.00,
    completed_exchanges INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role_status (role, status),
    INDEX idx_users_community (community)
) ENGINE=InnoDB;

-- 2. Categories
CREATE TABLE Categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    icon_key VARCHAR(40) NOT NULL DEFAULT 'box'
) ENGINE=InnoDB;

-- 3. Resources
CREATE TABLE Resources (
    resource_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL,
    category_id INT NOT NULL,
    title VARCHAR(140) NOT NULL,
    description TEXT NOT NULL,
    item_condition ENUM('NEW', 'LIKE_NEW', 'GOOD', 'FAIR') NOT NULL DEFAULT 'GOOD',
    resource_type ENUM('LENDING', 'DONATION') NOT NULL DEFAULT 'LENDING',
    availability ENUM('AVAILABLE', 'RESERVED', 'UNAVAILABLE') NOT NULL DEFAULT 'AVAILABLE',
    location VARCHAR(120) NOT NULL,
    return_period_days INT NULL,
    is_removed BOOLEAN NOT NULL DEFAULT FALSE,
    view_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_resources_owner FOREIGN KEY (owner_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_resources_category FOREIGN KEY (category_id) REFERENCES Categories(category_id) ON DELETE RESTRICT,
    CONSTRAINT chk_return_period CHECK (
        (resource_type = 'DONATION' AND return_period_days IS NULL)
        OR (resource_type = 'LENDING' AND return_period_days IS NOT NULL AND return_period_days > 0)
    ),
    INDEX idx_resources_search (is_removed, availability, resource_type, category_id),
    INDEX idx_resources_location (location),
    INDEX idx_resources_owner (owner_id)
) ENGINE=InnoDB;

-- 4. Borrow_Requests
CREATE TABLE Borrow_Requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    resource_id INT NOT NULL,
    requester_id INT NOT NULL,
    request_type ENUM('BORROW', 'DONATION') NOT NULL,
    message VARCHAR(500) NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_requests_resource FOREIGN KEY (resource_id) REFERENCES Resources(resource_id) ON DELETE CASCADE,
    CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_requests_resource_status (resource_id, status),
    INDEX idx_requests_requester (requester_id, status)
) ENGINE=InnoDB;

-- 5. Exchanges
CREATE TABLE Exchanges (
    exchange_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL UNIQUE,
    resource_id INT NOT NULL,
    owner_id INT NOT NULL,
    requester_id INT NOT NULL,
    exchange_status ENUM('AWAITING_HANDOVER', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'AWAITING_HANDOVER',
    handed_over_at TIMESTAMP NULL,
    due_date TIMESTAMP NULL,
    returned_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exchanges_request FOREIGN KEY (request_id) REFERENCES Borrow_Requests(request_id) ON DELETE CASCADE,
    CONSTRAINT fk_exchanges_resource FOREIGN KEY (resource_id) REFERENCES Resources(resource_id) ON DELETE CASCADE,
    CONSTRAINT fk_exchanges_owner FOREIGN KEY (owner_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_exchanges_requester FOREIGN KEY (requester_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_exchanges_status (exchange_status),
    INDEX idx_exchanges_participants (owner_id, requester_id)
) ENGINE=InnoDB;

-- 6. Reviews
CREATE TABLE Reviews (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    exchange_id INT NOT NULL,
    reviewer_id INT NOT NULL,
    reviewee_id INT NOT NULL,
    rating TINYINT NOT NULL,
    comment VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_exchange FOREIGN KEY (exchange_id) REFERENCES Exchanges(exchange_id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_reviewee FOREIGN KEY (reviewee_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT uq_review_per_exchange_reviewer UNIQUE (exchange_id, reviewer_id),
    INDEX idx_reviews_reviewee (reviewee_id)
) ENGINE=InnoDB;

-- 7. Notifications
CREATE TABLE Notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    type ENUM('REQUEST_NEW', 'REQUEST_ACCEPTED', 'REQUEST_REJECTED', 'RETURN_REMINDER', 'EXCHANGE_COMPLETED', 'ANNOUNCEMENT') NOT NULL,
    title VARCHAR(140) NOT NULL,
    message VARCHAR(500) NOT NULL,
    link_url VARCHAR(255) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB;

-- 8. Reports
CREATE TABLE Reports (
    report_id INT AUTO_INCREMENT PRIMARY KEY,
    reporter_id INT NOT NULL,
    resource_id INT NULL,
    reported_user_id INT NULL,
    reason VARCHAR(120) NOT NULL,
    details VARCHAR(600) NOT NULL,
    status ENUM('OPEN', 'RESOLVED', 'DISMISSED') NOT NULL DEFAULT 'OPEN',
    admin_note VARCHAR(400) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES Users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reports_resource FOREIGN KEY (resource_id) REFERENCES Resources(resource_id) ON DELETE SET NULL,
    CONSTRAINT fk_reports_reported_user FOREIGN KEY (reported_user_id) REFERENCES Users(user_id) ON DELETE SET NULL,
    INDEX idx_reports_status (status, created_at)
) ENGINE=InnoDB;
