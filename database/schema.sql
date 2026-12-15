CREATE DATABASE IF NOT EXISTS foodradar_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE foodradar_db;

-- Four application tables. Google Places results are not copied into MySQL.
CREATE TABLE IF NOT EXISTS users (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL,
 email VARCHAR(190) NOT NULL UNIQUE, password_hash VARCHAR(100) NOT NULL,
 role VARCHAR(20) NOT NULL DEFAULT 'USER', active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL, updated_at DATETIME NOT NULL,
 INDEX idx_users_role_status(role,active)
);
CREATE TABLE IF NOT EXISTS favourites (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL,
 google_place_id VARCHAR(180) NOT NULL, place_name VARCHAR(200), created_at DATETIME NOT NULL,
 CONSTRAINT fk_favourites_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
 CONSTRAINT uk_favourite_user_place UNIQUE(user_id,google_place_id)
);
CREATE TABLE IF NOT EXISTS search_history (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL,
 location_label VARCHAR(180), radius_meters INT, search_keyword VARCHAR(100),
 price_filter VARCHAR(30), rating_filter DOUBLE, created_at DATETIME NOT NULL,
 CONSTRAINT fk_history_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_search_user_date(user_id,created_at)
);
CREATE TABLE IF NOT EXISTS food_guides (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, title VARCHAR(120) NOT NULL, area VARCHAR(180) NOT NULL,
 category VARCHAR(60) NOT NULL, description VARCHAR(1000) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME NOT NULL, updated_at DATETIME NOT NULL
);

-- Sample FoodRadar guide data. Admin accounts are created from environment variables on startup.
INSERT INTO food_guides(title,area,category,description,active,created_at,updated_at)
SELECT 'Cafe hopping around Kharghar','Kharghar, Navi Mumbai','Cafe','A starter guide to exploring cafes around the station and nearby sectors. Check current opening hours and details before travelling.',TRUE,NOW(),NOW()
WHERE NOT EXISTS (SELECT 1 FROM food_guides WHERE title='Cafe hopping around Kharghar');
INSERT INTO food_guides(title,area,category,description,active,created_at,updated_at)
SELECT 'Quick lunch options in CBD Belapur','CBD Belapur, Navi Mumbai','Lunch','Explore nearby lunch places and compare current ratings, indicative price levels and directions in FoodRadar.',TRUE,NOW(),NOW()
WHERE NOT EXISTS (SELECT 1 FROM food_guides WHERE title='Quick lunch options in CBD Belapur');
