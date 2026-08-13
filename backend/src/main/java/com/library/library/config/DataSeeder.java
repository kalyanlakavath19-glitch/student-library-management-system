package com.library.library.config;

import com.library.library.entity.*;
import com.library.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initSampleData(
            UserRepository userRepository,
            StudentRepository studentRepository,
            CategoryRepository categoryRepository,
            BookRepository bookRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed or update Admin password
            userRepository.findByEmail("admin@library.com").ifPresentOrElse(admin -> {
                if (!passwordEncoder.matches("Admin@123", admin.getPassword())) {
                    admin.setPassword(passwordEncoder.encode("Admin@123"));
                    userRepository.save(admin);
                }
            }, () -> {
                User admin = new User("Library Admin", "admin@library.com", passwordEncoder.encode("Admin@123"), Role.ADMIN);
                userRepository.save(admin);
            });

            // Ensure sample student passwords are valid
            userRepository.findByEmail("john.doe@student.com").ifPresent(student -> {
                if (!passwordEncoder.matches("Student@123", student.getPassword())) {
                    student.setPassword(passwordEncoder.encode("Student@123"));
                    userRepository.save(student);
                }
            });
            userRepository.findByEmail("jane.smith@student.com").ifPresent(student -> {
                if (!passwordEncoder.matches("Student@123", student.getPassword())) {
                    student.setPassword(passwordEncoder.encode("Student@123"));
                    userRepository.save(student);
                }
            });

            // Seed Categories if empty
            if (categoryRepository.count() == 0) {
                Category c1 = categoryRepository.save(new Category("Computer Science", "Software Development, Programming, Data Structures & Algorithms"));
                Category c2 = categoryRepository.save(new Category("Database Systems", "Relational Databases, SQL, NoSQL & Data Modeling"));
                Category c3 = categoryRepository.save(new Category("Networking & Security", "Computer Networks, Cyber Security, Protocols & Systems"));
                Category c4 = categoryRepository.save(new Category("Operating Systems", "System Architecture, Kernel Design, Unix & Process Management"));
                Category c5 = categoryRepository.save(new Category("Mathematics & Logic", "Discrete Mathematics, Linear Algebra & Applied Statistics"));

                // Seed Books
                if (bookRepository.count() == 0) {
                    bookRepository.save(new Book("Java Programming", "Herbert Schildt", "978-1260440232", "McGraw-Hill", 2021, c1, 5, 5));
                    bookRepository.save(new Book("Effective Java", "Joshua Bloch", "978-0134685991", "Addison-Wesley", 2018, c1, 4, 4));
                    bookRepository.save(new Book("Database System Concepts", "Abraham Silberschatz", "978-0078022159", "McGraw-Hill", 2019, c2, 6, 6));
                    bookRepository.save(new Book("Computer Networks", "Andrew S. Tanenbaum", "978-0132126953", "Pearson", 2020, c3, 3, 3));
                    bookRepository.save(new Book("Operating System Concepts", "Abraham Silberschatz", "978-1118063330", "Wiley", 2018, c4, 4, 4));
                }
            }

            // Seed Sample Students if empty
            if (studentRepository.count() == 0) {
                if (!userRepository.existsByEmail("john.doe@student.com")) {
                    User u1 = new User("John Doe", "john.doe@student.com", passwordEncoder.encode("Student@123"), Role.STUDENT);
                    Student s1 = new Student("CSE2024001", "Computer Science", 4, "9876543210", u1);
                    studentRepository.save(s1);
                }
                if (!userRepository.existsByEmail("jane.smith@student.com")) {
                    User u2 = new User("Jane Smith", "jane.smith@student.com", passwordEncoder.encode("Student@123"), Role.STUDENT);
                    Student s2 = new Student("CSE2024002", "Computer Science", 3, "9123456789", u2);
                    studentRepository.save(s2);
                }
            }

        };
    }
}
