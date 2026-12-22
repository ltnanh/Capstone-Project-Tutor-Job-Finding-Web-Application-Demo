package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.PaymentSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentSessionRepository extends JpaRepository<PaymentSession, String> {
    List<PaymentSession> findByWalletIdOrderByCreatedAtDesc(String walletId);
}
