package com.pixservice.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyKeyJpaRepository extends JpaRepository<IdempotencyKeyJpaEntity, java.util.UUID> {
    Optional<IdempotencyKeyJpaEntity> findByScopeAndKeyValue(String scope, String keyValue);
}



