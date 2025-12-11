package com.pixservice.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, UUID> {
    List<TransactionJpaEntity> findByWalletIdOrderByCreatedAtAsc(UUID walletId);

    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount " +
           "WHEN t.type = 'PIX_TRANSFER_IN' THEN t.amount " +
           "ELSE -t.amount END), 0) FROM TransactionJpaEntity t " +
           "WHERE t.walletId = :walletId AND t.createdAt <= :until")
    BigDecimal calculateBalanceUntil(@Param("walletId") UUID walletId, @Param("until") LocalDateTime until);
}



