package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, String> {
    Optional<Wallet> findByTutorId(String tutorId);
}
