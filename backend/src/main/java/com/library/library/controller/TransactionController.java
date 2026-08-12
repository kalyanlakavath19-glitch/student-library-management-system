package com.library.library.controller;

import com.library.library.dto.TransactionRequest;
import com.library.library.dto.TransactionResponse;
import com.library.library.service.LibraryTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final LibraryTransactionService transactionService;

    public TransactionController(LibraryTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        List<TransactionResponse> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
        TransactionResponse transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByStudentId(@PathVariable Long studentId) {
        List<TransactionResponse> transactions = transactionService.getTransactionsByStudentId(studentId);
        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/issue")
    public ResponseEntity<TransactionResponse> issueBook(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse transaction = transactionService.issueBook(request);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<TransactionResponse> returnBook(@PathVariable Long id) {
        TransactionResponse transaction = transactionService.returnBook(id);
        return ResponseEntity.ok(transaction);
    }
}
