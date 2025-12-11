package com.pixservice.domain.transaction.repository;

import com.pixservice.domain.transaction.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    List<Transaction> findByWalletId(UUID walletId);
    BigDecimal calculateBalanceUntil(UUID walletId, LocalDateTime until);
}



