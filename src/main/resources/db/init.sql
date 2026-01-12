-- DDL and seed data for Phase 1

-- Roles
CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Users
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now() NOT NULL,
    enabled BOOLEAN DEFAULT true NOT NULL
);

-- join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id INT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Destinations
CREATE TABLE IF NOT EXISTS destinations (
    id SERIAL PRIMARY KEY,
    country VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    description TEXT
);
CREATE INDEX IF NOT EXISTS idx_dest_city ON destinations(city);

-- images
CREATE TABLE IF NOT EXISTS destination_images (
    destination_id INT REFERENCES destinations(id) ON DELETE CASCADE,
    image_url TEXT
);

-- Voyages
CREATE TABLE IF NOT EXISTS voyages (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    seats_available INT NOT NULL,
    destination_id INT REFERENCES destinations(id),
    version BIGINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_voyage_start_date ON voyages(start_date);

-- Hotels
CREATE TABLE IF NOT EXISTS hotels (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    rating INT,
    rooms_available INT NOT NULL,
    version BIGINT DEFAULT 0
);

-- Flights
CREATE TABLE IF NOT EXISTS flights (
    id SERIAL PRIMARY KEY,
    airline VARCHAR(200) NOT NULL,
    depart_at TIMESTAMP NOT NULL,
    arrive_at TIMESTAMP NOT NULL,
    seats_available INT NOT NULL,
    version BIGINT DEFAULT 0
);

-- Reservations
CREATE TABLE IF NOT EXISTS reservations (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE SET NULL,
    voyage_id INT REFERENCES voyages(id) ON DELETE SET NULL,
    flight_id INT REFERENCES flights(id) ON DELETE SET NULL,
    hotel_id INT REFERENCES hotels(id) ON DELETE SET NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now() NOT NULL,
    amount NUMERIC(12,2) NOT NULL
);

-- Reviews
CREATE TABLE IF NOT EXISTS reviews (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id) ON DELETE SET NULL,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment TEXT
);

-- Seed roles
INSERT INTO roles (name) VALUES ('ROLE_CLIENT') ON CONFLICT DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT DO NOTHING;

-- Note: Passwords inserted here are bcrypt hashes for demo purposes ONLY (change in production).
-- The example hashes below correspond to sample passwords and MUST be replaced for production.
INSERT INTO users (username, email, password_hash) VALUES
('client1', 'client1@example.com', '$2a$10$Bu2qG1x9qTQZlQx1mZKXyOLm0a3G6l0z1q7FQKZ/8h1oK0vZk1cW6'),
('admin', 'admin@example.com', '$2a$10$CwTycUXWue0Thq9StjUM0uJ8r2lXzYjJg1e7zKq8hQf1oN7fM5P2y')
ON CONFLICT DO NOTHING;

-- assign roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'client1' AND r.name = 'ROLE_CLIENT'
ON CONFLICT DO NOTHING;
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

-- Seed destinations
INSERT INTO destinations (country, city, description) VALUES
('France', 'Paris', 'Capitale, musées et gastronomie.'),
('Espagne', 'Barcelone', 'Plage, architecture Gaudí.'),
('Japon', 'Tokyo', 'Métropole moderne et traditions.')
ON CONFLICT DO NOTHING;

-- Seed voyages
INSERT INTO voyages (title, type, price, start_date, end_date, seats_available, destination_id) VALUES
('Paris Week-end', 'CITY_BREAK', 299.99, '2026-06-05', '2026-06-07', 20, (SELECT id FROM destinations WHERE city='Paris')),
('Barcelone Soleil', 'BEACH', 599.00, '2026-07-01', '2026-07-08', 15, (SELECT id FROM destinations WHERE city='Barcelone')),
('Circuit Japon 10j', 'CIRCUIT', 2499.00, '2026-09-10', '2026-09-20', 10, (SELECT id FROM destinations WHERE city='Tokyo')),
('Escapade Provence', 'NATURE', 399.00, '2026-05-15', '2026-05-20', 12, (SELECT id FROM destinations WHERE city='Paris'))
ON CONFLICT DO NOTHING;

-- Seed hotels
INSERT INTO hotels (name, city, rating, rooms_available) VALUES
('Hotel Paris Centre', 'Paris', 4, 8),
('Barcelone Sea View', 'Barcelone', 5, 5)
ON CONFLICT DO NOTHING;

-- Seed flights
INSERT INTO flights (airline, depart_at, arrive_at, seats_available) VALUES
('Air France', '2026-06-05 08:00:00', '2026-06-05 10:00:00', 150),
('Iberia', '2026-07-01 09:30:00', '2026-07-01 11:15:00', 120)
ON CONFLICT DO NOTHING;

-- Example reservations (empty to start)

-- End of init.sql
