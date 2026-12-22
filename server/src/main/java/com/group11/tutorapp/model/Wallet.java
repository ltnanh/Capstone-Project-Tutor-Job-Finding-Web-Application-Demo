package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @Column(name = "wallet_id", length = 36)
    private String walletId = UUID.randomUUID().toString();

    @Column(name = "tutor_id", length = 36, nullable = false, unique = true)
    private String tutorId;

    @Column(name = "available_balance", precision = 12, scale = 2, nullable = false)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(name = "reserved_balance", precision = 12, scale = 2, nullable = false)
    private BigDecimal reservedBalance = BigDecimal.ZERO;

    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public BigDecimal getAvailableBalance() { return availableBalance; }
    public void setAvailableBalance(BigDecimal availableBalance) { this.availableBalance = availableBalance; }
    public BigDecimal getReservedBalance() { return reservedBalance; }
    public void setReservedBalance(BigDecimal reservedBalance) { this.reservedBalance = reservedBalance; }
}
