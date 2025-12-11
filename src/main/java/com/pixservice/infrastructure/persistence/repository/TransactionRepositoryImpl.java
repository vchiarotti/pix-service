package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.transaction.Transaction;
import com.pixservice.domain.transaction.TransactionType;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.infrastructure.persistence.jpa.TransactionJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.TransactionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TransactionRepositoryImpl implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    @Override
    public Transaction save(Transaction transaction) {
        TransactionJpaEntity entity = toEntity(transaction);
        TransactionJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Transaction> findByWalletId(UUID walletId) {
        return jpaRepository.findByWalletIdOrderByCreatedAtAsc(walletId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateBalanceUntil(UUID walletId, LocalDateTime until) {
        BigDecimal result = jpaRepository.calculateBalanceUntil(walletId, until);
        return result != null ? result : BigDecimal.ZERO;
    }

    private TransactionJpaEntity toEntity(Transaction transaction) {
        TransactionJpaEntity entity = new TransactionJpaEntity();
        entity.setId(transaction.getId());
        entity.setWalletId(transaction.getWalletId());
        entity.setType(transaction.getType().name());
        entity.setAmount(transaction.getAmount());
        entity.setPixTransferId(transaction.getPixTransferId());
        entity.setCreatedAt(transaction.getCreatedAt());
        return entity;
    }

    private Transaction toDomain(TransactionJpaEntity entity) {
        Transaction transaction = new Transaction();
        transaction.setId(entity.getId());
        transaction.setWalletId(entity.getWalletId());
        transaction.setType(TransactionType.valueOf(entity.getType()));
        transaction.setAmount(entity.getAmount());
        transaction.setPixTransferId(entity.getPixTransferId());
        transaction.setCreatedAt(entity.getCreatedAt());
        return transaction;
    }
}



