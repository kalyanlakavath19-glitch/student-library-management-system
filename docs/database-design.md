# Database Design Document

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| STUDENTS : "1 to 1"
    CATEGORIES ||--o{ BOOKS : "1 to Many"
    STUDENTS ||--o{ LIBRARY_TRANSACTIONS : "1 to Many"
    BOOKS ||--o{ LIBRARY_TRANSACTIONS : "1 to Many"

    USERS {
        bigint id PK
        string name
        string email UK
        string password
        string role
    }

    STUDENTS {
        bigint id PK
        string roll_number UK
        string department
        int student_year
        string phone
        bigint user_id FK,UK
    }

    CATEGORIES {
        bigint id PK
        string name UK
        string description
    }

    BOOKS {
        bigint id PK
        string title
        string author
        string isbn UK
        string publisher
        int publication_year
        bigint category_id FK
        int total_copies
        int available_copies
    }

    LIBRARY_TRANSACTIONS {
        bigint id PK
        bigint student_id FK
        bigint book_id FK
        date issue_date
        date due_date
        date return_date
        string status
    }
```

---

## 2. Table Specifications

### Table: `users`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique user identifier |
| `name` | `VARCHAR(255)` | `NOT NULL` | Full user name |
| `email` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Unique email for authentication |
| `password` | `VARCHAR(255)` | `NOT NULL` | BCrypt encrypted password hash |
| `role` | `VARCHAR(50)` | `NOT NULL` | `ADMIN` or `STUDENT` |

### Table: `students`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique student record ID |
| `roll_number` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | College roll number |
| `department` | `VARCHAR(255)` | `NOT NULL` | Academic department |
| `student_year` | `INT` | `NOT NULL` | Academic year (1-4) |
| `phone` | `VARCHAR(255)` | `NOT NULL` | Contact number |
| `user_id` | `BIGINT` | `FOREIGN KEY, UNIQUE` | Associated user login ID |

### Table: `categories`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Category ID |
| `name` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Category name |
| `description` | `VARCHAR(500)` | `NULLABLE` | Category description |

### Table: `books`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Book ID |
| `title` | `VARCHAR(255)` | `NOT NULL` | Book title |
| `author` | `VARCHAR(255)` | `NOT NULL` | Book author |
| `isbn` | `VARCHAR(255)` | `NOT NULL, UNIQUE` | Unique ISBN number |
| `publisher` | `VARCHAR(255)` | `NULLABLE` | Publishing house |
| `publication_year` | `INT` | `NULLABLE` | Year published |
| `category_id` | `BIGINT` | `FOREIGN KEY` | Category reference |
| `total_copies` | `INT` | `NOT NULL` | Total copies owned |
| `available_copies` | `INT` | `NOT NULL` | Currently available copies |

### Table: `library_transactions`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Transaction ID |
| `student_id` | `BIGINT` | `FOREIGN KEY` | Borrowing student ID |
| `book_id` | `BIGINT` | `FOREIGN KEY` | Borrowed book ID |
| `issue_date` | `DATE` | `NOT NULL` | Date book was issued |
| `due_date` | `DATE` | `NOT NULL` | Return deadline date |
| `return_date` | `DATE` | `NULLABLE` | Actual return date |
| `status` | `VARCHAR(50)` | `NOT NULL` | `ISSUED` or `RETURNED` |
