-- BEAUTY ZONE - MySQL 8 schema and sample data
-- OPTIONAL: the application creates these tables itself (spring.jpa.hibernate.ddl-auto=update)
-- and seeds the demo accounts, services and slots on first start. Use this script only if
-- you prefer to create the database manually first.

CREATE DATABASE IF NOT EXISTS beautyzone_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE beautyzone_db;

CREATE TABLE IF NOT EXISTS roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  password VARCHAR(255) NOT NULL,
  address VARCHAR(255),
  enabled BIT NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS services (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(60) NOT NULL,
  description VARCHAR(1500) NOT NULL,
  image_url VARCHAR(300),
  price DECIMAL(10,2) NOT NULL,
  duration_minutes INT NOT NULL,
  available BIT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS appointment_slots (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  slot_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  available BIT NOT NULL DEFAULT 1,
  booked BIT NOT NULL DEFAULT 0,
  version BIGINT,
  CONSTRAINT uk_slot_date_start UNIQUE (slot_date, start_time)
);

CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_ref VARCHAR(24) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL,
  service_id BIGINT NOT NULL,
  slot_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL,
  notes VARCHAR(500),
  admin_remark VARCHAR(500),
  total_amount DECIMAL(10,2) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_b_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_b_service FOREIGN KEY (service_id) REFERENCES services(id),
  CONSTRAINT fk_b_slot FOREIGN KEY (slot_id) REFERENCES appointment_slots(id)
);

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  method VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  transaction_ref VARCHAR(60),
  paid_at DATETIME(6),
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_p_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- ---------- sample data ----------
INSERT IGNORE INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_CUSTOMER');

INSERT INTO services (name, category, description, image_url, price, duration_minutes, available)
SELECT * FROM (
  SELECT 'Bridal Makeup' AS name, 'Bridal' AS category, 'Your wedding-day look, designed around your outfit and skin tone, with a long-wear finish.' AS description, '/images/services/bridal-makeup.svg' AS image_url, 25000.00 AS price, 180 AS duration_minutes, 1 AS available
  UNION ALL SELECT 'Engagement Makeup','Bridal','A soft, camera-ready look for your engagement ceremony.','/images/services/engagement-makeup.svg',12000,120,1
  UNION ALL SELECT 'Reception Makeup','Bridal','An evening-glam finish for your reception.','/images/services/reception-makeup.svg',15000,150,1
  UNION ALL SELECT 'HD Makeup','Makeup','High-definition makeup that stays natural on camera.','/images/services/hd-makeup.svg',9000,90,1
  UNION ALL SELECT 'Party Makeup','Makeup','Fresh, polished makeup for parties and functions.','/images/services/party-makeup.svg',4500,60,1
  UNION ALL SELECT 'Hair Styling','Hair','Braids, buns, curls and half-up styles set to last.','/images/services/hair-styling.svg',3000,60,1
  UNION ALL SELECT 'Saree Draping','Styling','Neat pleats and secure pinning in the drape you want.','/images/services/saree-draping.svg',1500,30,1
  UNION ALL SELECT 'Pre-Bridal Packages','Packages','Facial, body polish, manicure, pedicure and hair spa in one session.','/images/services/pre-bridal-packages.svg',18000,240,1
  UNION ALL SELECT 'Facial and Skin Care','Skin Care','Deep-cleansing facial matched to your skin type.','/images/services/facial-skin-care.svg',2500,75,1
  UNION ALL SELECT 'Mehendi Services','Mehendi','Fine-line bridal and festive mehendi with natural henna.','/images/services/mehendi-services.svg',5000,120,1
) AS seed
WHERE (SELECT COUNT(*) FROM services) = 0;

-- 21 days of slots, five per day
INSERT IGNORE INTO appointment_slots (slot_date, start_time, end_time, available, booked, version)
WITH RECURSIVE d AS (
  SELECT CURDATE() AS dt, 0 AS n UNION ALL SELECT dt + INTERVAL 1 DAY, n + 1 FROM d WHERE n < 20
)
SELECT d.dt, t.s, ADDTIME(t.s, '02:00:00'), 1, 0, 0
FROM d CROSS JOIN (
  SELECT '09:00:00' AS s UNION ALL SELECT '11:00:00' UNION ALL SELECT '13:00:00'
  UNION ALL SELECT '15:00:00' UNION ALL SELECT '17:00:00'
) t;

-- Demo logins (admin@beautyzone.com / Admin@123 and customer@beautyzone.com / Customer@123)
-- are created by the application on first start, because passwords are stored as BCrypt hashes.
