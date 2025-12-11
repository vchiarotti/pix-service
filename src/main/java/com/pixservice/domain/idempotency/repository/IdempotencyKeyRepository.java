package com.pixservice.domain.idempotency.repository;

import com.pixservice.domain.idempotency.IdempotencyKey;

import java.util.Optional;

public interface IdempotencyKeyRepository {
    IdempotencyKey save(IdempotencyKey idempotencyKey);
    Optional<IdempotencyKey> findByScopeAndKeyValue(String scope, String keyValue);
}



