-- Student Library Management System - Sample Data Script
USE student_library;

-- Insert Admin User (Password: Admin@123)
INSERT INTO users (name, email, password, role) VALUES 
('Library Admin', 'admin@library.com', '$2a$10$ighrCUhy3JD0hqe6/guHlu4oFyA5ZtUCi4Dsu04euDCrh70AJgr0y', 'ADMIN')
ON DUPLICATE KEY UPDATE password='$2a$10$ighrCUhy3JD0hqe6/guHlu4oFyA5ZtUCi4Dsu04euDCrh70AJgr0y';

-- Insert Sample Categories
INSERT INTO categories (name, description) VALUES
('Computer Science', 'Software Development, Programming, Data Structures & Algorithms'),
('Database Systems', 'Relational Databases, SQL, NoSQL & Data Modeling'),
('Networking & Security', 'Computer Networks, Cyber Security, Protocols & Systems'),
('Operating Systems', 'System Architecture, Kernel Design, Unix & Process Management'),
('Mathematics & Logic', 'Discrete Mathematics, Linear Algebra & Applied Statistics')
ON DUPLICATE KEY UPDATE id=id;

-- Insert Sample Books
INSERT INTO books (title, author, isbn, publisher, publication_year, category_id, total_copies, available_copies) VALUES
('Java Programming', 'Herbert Schildt', '978-1260440232', 'McGraw-Hill', 2021, 1, 5, 5),
('Effective Java', 'Joshua Bloch', '978-0134685991', 'Addison-Wesley', 2018, 1, 4, 4),
('Database System Concepts', 'Abraham Silberschatz', '978-0078022159', 'McGraw-Hill', 2019, 2, 6, 6),
('Computer Networks', 'Andrew S. Tanenbaum', '978-0132126953', 'Pearson', 2020, 3, 3, 3),
('Operating System Concepts', 'Abraham Silberschatz', '978-1118063330', 'Wiley', 2018, 4, 4, 4)
ON DUPLICATE KEY UPDATE id=id;

-- Insert Sample Students & Associated Users (Password: Student@123 -> BCrypt hash)
INSERT INTO users (name, email, password, role) VALUES
('John Doe', 'john.doe@student.com', '$2a$10$3X5pLm/aJexj8Hh9OVykpO.wXW5MnCTp3gGfaOed2Bzq4v3toPYeu', 'STUDENT'),
('Jane Smith', 'jane.smith@student.com', '$2a$10$3X5pLm/aJexj8Hh9OVykpO.wXW5MnCTp3gGfaOed2Bzq4v3toPYeu', 'STUDENT')
ON DUPLICATE KEY UPDATE password=VALUES(password);


INSERT INTO students (roll_number, department, student_year, phone, user_id) VALUES
('CSE2024001', 'Computer Science', 4, '9876543210', 2),
('CSE2024002', 'Computer Science', 3, '9123456789', 3)
ON DUPLICATE KEY UPDATE id=id;
