-- Sample Data Initialization Script
-- This script can be run after the application has created the schema

-- Insert Sample Users
INSERT INTO users (email, password, first_name, last_name, role) VALUES 
('admin@example.com', '$2a$10$slYQmyNdGzin7olVi9hK2OPST9/PgBkqquzi.Ss7KIUgO2t0jKMUm', 'Admin', 'User', 'ADMIN'),
('customer1@example.com', '$2a$10$slYQmyNdGzin7olVi9hK2OPST9/PgBkqquzi.Ss7KIUgO2t0jKMUm', 'John', 'Doe', 'CUSTOMER'),
('customer2@example.com', '$2a$10$slYQmyNdGzin7olVi9hK2OPST9/PgBkqquzi.Ss7KIUgO2t0jKMUm', 'Jane', 'Smith', 'CUSTOMER');

-- Note: All passwords above are hashed BCrypt versions of "password123"
-- You can verify this using online BCrypt validators or your application

-- Insert Sample Videos
INSERT INTO videos (title, director, genre, availability_status, created_at) VALUES 
('The Matrix', 'Lana Wachowski', 'Sci-Fi', true, UNIX_TIMESTAMP() * 1000),
('Inception', 'Christopher Nolan', 'Sci-Fi', true, UNIX_TIMESTAMP() * 1000),
('The Shawshank Redemption', 'Frank Darabont', 'Drama', true, UNIX_TIMESTAMP() * 1000),
('Forrest Gump', 'Robert Zemeckis', 'Drama', true, UNIX_TIMESTAMP() * 1000),
('The Dark Knight', 'Christopher Nolan', 'Action', true, UNIX_TIMESTAMP() * 1000),
('Pulp Fiction', 'Quentin Tarantino', 'Crime', true, UNIX_TIMESTAMP() * 1000),
('The Godfather', 'Francis Ford Coppola', 'Crime', true, UNIX_TIMESTAMP() * 1000),
('Interstellar', 'Christopher Nolan', 'Sci-Fi', true, UNIX_TIMESTAMP() * 1000);
