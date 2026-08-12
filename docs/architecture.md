# System Architecture - Student Library Management System

## 1. Overview

The **Student Library Management System** is built using a clean, modern layered architecture separating the frontend client interface, backend REST services, security context, and database persistence layer.

```mermaid
graph TD
    Client["Frontend Client (HTML5 / CSS3 / Vanilla JS)"]
    Controller["REST Controller Layer"]
    Service["Business Service Layer"]
    Repo["Spring Data JPA Repository Layer"]
    DB[("MySQL / H2 Database")]
    Security["Spring Security + JWT Filter"]

    Client -->|HTTP / REST + Bearer JWT| Security
    Security --> Controller
    Controller --> Service
    Service --> Repo
    Repo --> DB
```

---

## 2. Layered Architecture Breakdown

### Frontend Layer
- **HTML5 & CSS3**: Semantic UI structure and responsive custom CSS design system using Google Fonts (Inter & Outfit).
- **Vanilla JavaScript**: Pure JS without frameworks, utilizing modular scripts (`api.js`, `auth.js`, `books.js`, `students.js`, `transactions.js`, `dashboard.js`) and standard `fetch()` API.
- **JWT Storage**: JWT token persisted in browser `localStorage` and automatically attached as `Authorization: Bearer <token>` header for authenticated API calls.

### Security Layer (Spring Security 6 + JWT)
- **Stateful Authentication / Stateless Session**: Uses `OncePerRequestFilter` (`JwtAuthenticationFilter`) to inspect incoming requests.
- **BCrypt Hashing**: Encrypts all passwords prior to database storage.
- **Role-Based Access Control (RBAC)**:
  - `ADMIN`: Full CRUD privileges over books, categories, students, and transaction processing.
  - `STUDENT`: Read access to book catalog, personal profile, and personal borrowing history.

### Controller Layer (`com.library.library.controller`)
- Exposes RESTful JSON endpoints.
- Validates incoming payloads using `@Valid` and Jakarta Bean Validation.
- Delegates 100% of execution logic to the service layer (zero business logic in controllers).

### Service Layer (`com.library.library.service`)
- Contains all core business rules:
  - Book availability tracking (`availableCopies` recalculation).
  - Validation of issue/return states (preventing double-returns or issuing when copies = 0).
  - Cascaded creation of student user profiles.

### Repository Layer (`com.library.library.repository`)
- Extends `JpaRepository` for type-safe data access.
- Uses JPQL queries for custom searches (`searchBooks`).

### Persistence Layer (`com.library.library.entity`)
- JPA entities mapped with Hibernate annotations (`@Entity`, `@Table`, `@OneToOne`, `@ManyToOne`).
- Unidirectional relationships prevent JSON serialization recursion loops.
