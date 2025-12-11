package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.idempotency.IdempotencyKey;
import com.pixservice.domain.idempotency.repository.IdempotencyKeyRepository;
import com.pixservice.infrastructure.persistence.jpa.IdempotencyKeyJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.IdempotencyKeyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IdempotencyKeyRepositoryImpl implements IdempotencyKeyRepository {

    private final IdempotencyKeyJpaRepository jpaRepository;

    @Override
    public IdempotencyKey save(IdempotencyKey idempotencyKey) {
        IdempotencyKeyJpaEntity entity = toEntity(idempotencyKey);
        IdempotencyKeyJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<IdempotencyKey> findByScopeAndKeyValue(String scope, String keyValue) {
        return jpaRepository.findByScopeAndKeyValue(scope, keyValue)
                .map(this::toDomain);
    }

    private IdempotencyKeyJpaEntity toEntity(IdempotencyKey idempotencyKey) {
        IdempotencyKeyJpaEntity entity = new IdempotencyKeyJpaEntity();
        entity.setId(idempotencyKey.getId());
        entity.setScope(idempotencyKey.getScope());
        entity.setKeyValue(idempotencyKey.getKeyValue());
        entity.setResponseData(idempotencyKey.getResponseData());
        entity.setCreatedAt(idempotencyKey.getCreatedAt());
        return entity;
    }

    private IdempotencyKey toDomain(IdempotencyKeyJpaEntity entity) {
        IdempotencyKey idempotencyKey = new IdempotencyKey();
        idempotencyKey.setId(entity.getId());
        idempotencyKey.setScope(entity.getScope());
        idempotencyKey.setKeyValue(entity.getKeyValue());
        idempotencyKey.setResponseData(entity.getResponseData());
        idempotencyKey.setCreatedAt(entity.getCreatedAt());
        return idempotencyKey;
    }
}



