package com.library.library.repository;

import com.library.library.entity.LibraryTransaction;
import com.library.library.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibraryTransactionRepository extends JpaRepository<LibraryTransaction, Long> {

    List<LibraryTransaction> findByStudentId(Long studentId);

    List<LibraryTransaction> findByStatus(TransactionStatus status);

    List<LibraryTransaction> findByStudentIdAndStatus(Long studentId, TransactionStatus status);

    long countByStatus(TransactionStatus status);
}
