package com.library.library.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class TransactionRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Book ID is required")
    private Long bookId;

    private LocalDate dueDate;

    public TransactionRequest() {
    }

    public TransactionRequest(Long studentId, Long bookId, LocalDate dueDate) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.dueDate = dueDate;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
