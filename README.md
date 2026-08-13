# Student Library Management System

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen.svg)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-blue.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![Frontend](https://img.shields.io/badge/Frontend-HTML5%20%2F%20CSS3%20%2F%20Vanilla%20JS-red.svg)

A complete, production-grade **Student Library Management System** developed as a final-year Computer Science & Engineering (CSE) project. The project demonstrates a clean, layered RESTful architecture with role-based JWT security, comprehensive book/student/transaction CRUD operations, and a responsive HTML5/CSS3/Vanilla JavaScript frontend.

---
🔗 [Visit_Portal_Link] : https://student-library-management-system-puce.vercel.app

## 📌 Features

### 👨‍🎓 Student Portal
- **Registration & Login**: Secure student self-registration and JWT authentication.
- **Dashboard**: Track personal metrics (borrowed books, due soon, library collection).
- **Book Search & Catalog**: Search books by Title, Author, or ISBN with live availability indicators (`Available Copies / Total Copies`).
- **Borrowing History**: View current and past library transactions.

### 🛡️ Admin / Librarian Portal
- **Dashboard Overview**: Metrics overview (Total Books, Registered Students, Currently Issued, Available Copies, Overdue Books).
- **Book Management**: Full CRUD operations for books and categories with ISBN uniqueness & quantity constraint validations.
- **Student Directory**: Manage student records and profile attributes.
- **Issue & Return Workflow**:
  - Issue available books to students (auto-decrements available copies).
  - Process book returns (auto-increments available copies and marks transactions as `RETURNED`).
  - Guards against double-returning or issuing when available copies = 0.

---

## 🛠️ Technology Stack

### Backend
- **Language**: Java 21
- **Framework**: Spring Boot 3.3.2 (Spring Web, Spring Data JPA, Hibernate)
- **Security**: Spring Security 6, JWT (`jjwt 0.12.6`), BCrypt Password Hashing
- **Validation**: Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Min`, `@Email`)
- **Build Tool**: Maven (`mvnw` wrapper included)

### Frontend
- **Structure**: HTML5 Semantic Markup
- **Styling**: Modern CSS3 (CSS Variables, Flexbox/Grid, Glassmorphism, Micro-animations, Custom Badges)
- **Typography**: Google Fonts (Inter & Outfit)
- **Icons**: Font Awesome 6
- **Logic**: Vanilla JavaScript (Fetch API, Modular JS, LocalStorage JWT session management)

### Database
- **Primary Database**: MySQL 8.0+ (`student_library`)
- **In-Memory Fallback**: H2 Database (with MySQL compatibility mode enabled for zero-config local testing)

---

## 📂 Project Structure

```
student-library-management/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/library/library/
│   │   │   │   ├── controller/         # REST API Controllers (Book, Student, Category, Transaction, Auth, Dashboard)
│   │   │   │   ├── service/            # Core Business Logic & Validations
│   │   │   │   ├── repository/         # Spring Data JPA Interfaces
│   │   │   │   ├── entity/             # JPA Database Entities (User, Student, Book, Category, Transaction)
│   │   │   │   ├── dto/                # Data Transfer Objects & Requests/Responses
│   │   │   │   ├── security/           # JWT Utilities, Filter, SecurityConfig & UserDetailsService
│   │   │   │   ├── exception/          # Custom Exceptions & GlobalExceptionHandler (@RestControllerAdvice)
│   │   │   │   └── config/             # CORS Configuration & DataSeeder
│   │   │   └── resources/
│   │   │       └── application.properties
│   └── pom.xml
├── frontend/
│   ├── index.html                      # Landing Portal Page
│   ├── pages/
│   │   ├── login.html                  # Login Form
│   │   ├── register.html               # Student Registration Form
│   │   ├── admin-dashboard.html        # Admin Operations Dashboard
│   │   ├── student-dashboard.html      # Student Personal Dashboard
│   │   ├── books.html                  # Book Management & Catalog Search
│   │   ├── students.html               # Student Directory Management
│   │   └── transactions.html           # Issue / Return Books Interface
│   ├── css/                            # Modular CSS Stylesheets
│   └── js/                             # Modular JavaScript Client Scripts
├── database/
│   ├── schema.sql                      # Complete MySQL DDL Script
│   └── sample-data.sql                 # Sample Data Seed Script
├── docs/
│   ├── architecture.md                 # System Architecture & Diagrams
│   ├── api-documentation.md            # REST API Reference
│   └── database-design.md              # Database Schema & ER Diagram
├── .env.example                        # Template Environment Configuration
├── .gitignore
└── README.md
```

---

## 🚀 Quick Start & Installation

### 1. Prerequisites
- Java 21 JDK installed
- MySQL Server 8.0+ (Optional: embedded H2 is enabled by default if MySQL credentials are not passed)

### 2. Running the Backend

```bash
cd backend
mvn spring-boot:run
```
Or using Maven Wrapper on Windows:
```cmd
cd backend
mvnw.cmd spring-boot:run
```
The backend REST API will start on **`http://localhost:8080`**.

### 3. Serving the Frontend

Open `frontend/index.html` using VS Code Live Server (`http://127.0.0.1:5500`) or Python's HTTP server:
```bash
cd frontend
python -m http.server 3000
```
Open **`http://localhost:3000`** in your browser.

---

## 🔑 Default Credentials

The system automatically seeds initial sample data on startup:

| Account | Email | Password | Role |
|---|---|---|---|
| **Admin** | `admin@library.com` | `Admin@123` | `ADMIN` |
| **Student 1** | `john.doe@student.com` | `Student@123` | `STUDENT` |
| **Student 2** | `jane.smith@student.com` | `Student@123` | `STUDENT` |

---

## 🔒 Security Best Practices
- **No Hardcoded Secrets**: Secrets and database credentials are read via environment variables (`DB_PASSWORD`, `JWT_SECRET`).
- **Password Encryption**: All user passwords use BCrypt hashing before database storage.
- **Stateless JWT**: Sessions are stateless and token-verified on each request via Spring Security filters.

---

## 📄 License
This project is open-source under the MIT License.
