package com.library.library.controller;

import com.library.library.dto.DashboardStats;
import com.library.library.entity.Book;
import com.library.library.entity.LibraryTransaction;
import com.library.library.entity.TransactionStatus;
import com.library.library.repository.BookRepository;
import com.library.library.repository.CategoryRepository;
import com.library.library.repository.LibraryTransactionRepository;
import com.library.library.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final LibraryTransactionRepository transactionRepository;

    public DashboardController(BookRepository bookRepository,
                               StudentRepository studentRepository,
                               CategoryRepository categoryRepository,
                               LibraryTransactionRepository transactionRepository) {
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/admin/stats")
    public ResponseEntity<DashboardStats> getAdminDashboardStats() {
        long totalBooks = bookRepository.count();
        long totalStudents = studentRepository.count();
        long totalCategories = categoryRepository.count();
        long issuedCount = transactionRepository.countByStatus(TransactionStatus.ISSUED);

        List<Book> books = bookRepository.findAll();
        long totalAvailableCopies = books.stream().mapToLong(Book::getAvailableCopies).sum();

        List<LibraryTransaction> activeTransactions = transactionRepository.findByStatus(TransactionStatus.ISSUED);
        long overdueCount = activeTransactions.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()))
                .count();

        DashboardStats stats = new DashboardStats(totalBooks, totalStudents, totalCategories, issuedCount, totalAvailableCopies, overdueCount);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/student/stats/{studentId}")
    public ResponseEntity<DashboardStats> getStudentDashboardStats(@PathVariable Long studentId) {
        long totalBooks = bookRepository.count();
        long totalCategories = categoryRepository.count();

        List<LibraryTransaction> studentActiveTx = transactionRepository.findByStudentIdAndStatus(studentId, TransactionStatus.ISSUED);
        long issuedCount = studentActiveTx.size();

        long overdueCount = studentActiveTx.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()))
                .count();

        List<Book> books = bookRepository.findAll();
        long totalAvailableCopies = books.stream().mapToLong(Book::getAvailableCopies).sum();

        DashboardStats stats = new DashboardStats(totalBooks, 0, totalCategories, issuedCount, totalAvailableCopies, overdueCount);
        return ResponseEntity.ok(stats);
    }
}
