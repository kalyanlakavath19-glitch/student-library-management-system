package com.library.library.service;

import com.library.library.dto.TransactionRequest;
import com.library.library.dto.TransactionResponse;
import com.library.library.entity.Book;
import com.library.library.entity.LibraryTransaction;
import com.library.library.entity.Student;
import com.library.library.entity.TransactionStatus;
import com.library.library.exception.InvalidOperationException;
import com.library.library.exception.ResourceNotFoundException;
import com.library.library.repository.BookRepository;
import com.library.library.repository.LibraryTransactionRepository;
import com.library.library.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibraryTransactionService {

    private final LibraryTransactionRepository transactionRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;

    public LibraryTransactionService(LibraryTransactionRepository transactionRepository,
                                      StudentRepository studentRepository,
                                      BookRepository bookRepository) {
        this.transactionRepository = transactionRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TransactionResponse getTransactionById(Long id) {
        LibraryTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + id));
        return mapToResponse(transaction);
    }

    public List<TransactionResponse> getTransactionsByStudentId(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return transactionRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionResponse issueBook(TransactionRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + request.getStudentId()));

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + request.getBookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new InvalidOperationException("Book '" + book.getTitle() + "' is currently unavailable (0 available copies)");
        }

        // Decrement available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = request.getDueDate() != null ? request.getDueDate() : issueDate.plusDays(14);

        LibraryTransaction transaction = new LibraryTransaction();
        transaction.setStudent(student);
        transaction.setBook(book);
        transaction.setIssueDate(issueDate);
        transaction.setDueDate(dueDate);
        transaction.setStatus(TransactionStatus.ISSUED);

        LibraryTransaction savedTransaction = transactionRepository.save(transaction);
        return mapToResponse(savedTransaction);
    }

    @Transactional
    public TransactionResponse returnBook(Long transactionId) {
        LibraryTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        if (transaction.getStatus() == TransactionStatus.RETURNED) {
            throw new InvalidOperationException("This book has already been returned");
        }

        Book book = transaction.getBook();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new InvalidOperationException("Available copies cannot exceed total copies");
        }

        // Increment available copies
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        transaction.setReturnDate(LocalDate.now());
        transaction.setStatus(TransactionStatus.RETURNED);

        LibraryTransaction updatedTransaction = transactionRepository.save(transaction);
        return mapToResponse(updatedTransaction);
    }

    private TransactionResponse mapToResponse(LibraryTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getStudent().getId(),
                transaction.getStudent().getUser().getName(),
                transaction.getStudent().getRollNumber(),
                transaction.getBook().getId(),
                transaction.getBook().getTitle(),
                transaction.getBook().getIsbn(),
                transaction.getIssueDate(),
                transaction.getDueDate(),
                transaction.getReturnDate(),
                transaction.getStatus()
        );
    }
}
