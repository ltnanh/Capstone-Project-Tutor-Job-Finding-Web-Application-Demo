package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findByWalletIdOrderByCreatedAtDesc(String walletId);
    List<Transaction> findByReferenceId(String referenceId);
}
