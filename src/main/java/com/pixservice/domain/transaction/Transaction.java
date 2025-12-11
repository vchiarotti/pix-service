package com.pixservice.domain.transaction;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class Transaction {
    private UUID id;
    private UUID walletId;
    private TransactionType type;
    private BigDecimal amount;
    private UUID pixTransferId;
    private LocalDateTime createdAt;

    public Transaction() {}

    public Transaction(UUID walletId, TransactionType type, BigDecimal amount) {
        this.walletId = walletId;
        this.type = type;
        this.amount = amount;
    }

    public Transaction(UUID walletId, TransactionType type, BigDecimal amount, UUID pixTransferId) {
        this(walletId, type, amount);
        this.pixTransferId = pixTransferId;
    }
}



