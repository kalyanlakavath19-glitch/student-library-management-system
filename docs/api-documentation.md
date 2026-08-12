# REST API Documentation

Base URL: `http://localhost:8080/api`

---

## Authentication APIs

### 1. Student Registration
- **Endpoint**: `POST /auth/register`
- **Access**: Public
- **Request Body**:
```json
{
  "name": "John Doe",
  "email": "john.doe@student.com",
  "password": "StudentPassword123",
  "rollNumber": "CSE2024001",
  "department": "Computer Science",
  "year": 4,
  "phone": "9876543210"
}
```
- **Response** (`201 Created`):
```json
{
  "id": 1,
  "userId": 2,
  "name": "John Doe",
  "email": "john.doe@student.com",
  "rollNumber": "CSE2024001",
  "department": "Computer Science",
  "year": 4,
  "phone": "9876543210"
}
```

### 2. User Login
- **Endpoint**: `POST /auth/login`
- **Access**: Public
- **Request Body**:
```json
{
  "email": "admin@library.com",
  "password": "Admin@123"
}
```
- **Response** (`200 OK`):
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "id": 1,
  "name": "Library Admin",
  "email": "admin@library.com",
  "role": "ADMIN",
  "studentId": null
}
```

---

## Book Management APIs

### 1. Get All Books
- **Endpoint**: `GET /books`
- **Access**: `ADMIN`, `STUDENT`
- **Response** (`200 OK`):
```json
[
  {
    "id": 1,
    "title": "Java Programming",
    "author": "Herbert Schildt",
    "isbn": "978-1260440232",
    "publisher": "McGraw-Hill",
    "publicationYear": 2021,
    "categoryId": 1,
    "categoryName": "Computer Science",
    "totalCopies": 5,
    "availableCopies": 5
  }
]
```

### 2. Search Books
- **Endpoint**: `GET /books/search?keyword=java`
- **Access**: `ADMIN`, `STUDENT`

### 3. Create Book
- **Endpoint**: `POST /books`
- **Access**: `ADMIN`
- **Header**: `Authorization: Bearer <token>`
- **Request Body**:
```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "978-0132350884",
  "publisher": "Prentice Hall",
  "publicationYear": 2008,
  "categoryId": 1,
  "totalCopies": 3
}
```

---

## Transaction APIs

### 1. Issue Book
- **Endpoint**: `POST /transactions/issue`
- **Access**: `ADMIN`
- **Request Body**:
```json
{
  "studentId": 1,
  "bookId": 1,
  "dueDate": "2026-08-26"
}
```
- **Response** (`201 Created`):
```json
{
  "id": 1,
  "studentId": 1,
  "studentName": "John Doe",
  "rollNumber": "CSE2024001",
  "bookId": 1,
  "bookTitle": "Java Programming",
  "isbn": "978-1260440232",
  "issueDate": "2026-08-12",
  "dueDate": "2026-08-26",
  "returnDate": null,
  "status": "ISSUED"
}
```

### 2. Return Book
- **Endpoint**: `PUT /transactions/{id}/return`
- **Access**: `ADMIN`
- **Response** (`200 OK`):
```json
{
  "id": 1,
  "status": "RETURNED",
  "returnDate": "2026-08-12"
}
```
