package com.pixservice.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PixKeyJpaRepository extends JpaRepository<PixKeyJpaEntity, UUID> {
    Optional<PixKeyJpaEntity> findByKeyValue(String keyValue);
    Optional<PixKeyJpaEntity> findByWalletId(UUID walletId);
    boolean existsByKeyValue(String keyValue);
}



