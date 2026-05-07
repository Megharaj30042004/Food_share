CREATE DATABASE IF NOT EXISTS foodshare;
USE foodshare;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('Donor', 'Volunteer', 'NGO') NOT NULL,
  phone VARCHAR(20),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pickups (
  id INT AUTO_INCREMENT PRIMARY KEY,
  address VARCHAR(255) NOT NULL,
  location_lat DECIMAL(10, 8) NOT NULL,
  location_long DECIMAL(11, 8) NOT NULL,
  volunteer_id INT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pickups_volunteer
    FOREIGN KEY (volunteer_id) REFERENCES users(id)
    ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS food_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  quantity VARCHAR(80) NOT NULL,
  expiry_time DATETIME NOT NULL,
  status ENUM('Available', 'Reserved', 'PickedUp', 'Expired') NOT NULL DEFAULT 'Available',
  donor_id INT NOT NULL,
  pickup_id INT NOT NULL,
  description TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_food_items_donor
    FOREIGN KEY (donor_id) REFERENCES users(id)
    ON DELETE CASCADE,
  CONSTRAINT fk_food_items_pickup
    FOREIGN KEY (pickup_id) REFERENCES pickups(id)
    ON DELETE CASCADE
);

INSERT INTO users (name, email, password_hash, role, phone)
SELECT 'Demo Donor', 'donor@foodshare.test', SHA2('password123', 256), 'Donor', '9999999999'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'donor@foodshare.test');

INSERT INTO users (name, email, password_hash, role, phone)
SELECT 'Demo NGO', 'ngo@foodshare.test', SHA2('password123', 256), 'NGO', '8888888888'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'ngo@foodshare.test');

INSERT INTO pickups (address, location_lat, location_long)
SELECT 'MG Road, Bengaluru', 12.97560000, 77.60500000
WHERE NOT EXISTS (SELECT 1 FROM pickups WHERE address = 'MG Road, Bengaluru');

INSERT INTO food_items (title, quantity, expiry_time, status, donor_id, pickup_id, description)
SELECT 'Fresh vegetarian meals', '40 packets', DATE_ADD(NOW(), INTERVAL 8 HOUR), 'Available', u.id, p.id, 'Packed dinner meals ready for pickup.'
FROM users u
JOIN pickups p ON p.address = 'MG Road, Bengaluru'
WHERE u.email = 'donor@foodshare.test'
  AND NOT EXISTS (SELECT 1 FROM food_items WHERE title = 'Fresh vegetarian meals');

