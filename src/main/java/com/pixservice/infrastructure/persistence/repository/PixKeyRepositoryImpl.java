package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.wallet.PixKey;
import com.pixservice.domain.wallet.PixKeyType;
import com.pixservice.domain.wallet.repository.PixKeyRepository;
import com.pixservice.infrastructure.persistence.jpa.PixKeyJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.PixKeyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PixKeyRepositoryImpl implements PixKeyRepository {

    private final PixKeyJpaRepository jpaRepository;

    @Override
    public PixKey save(PixKey pixKey) {
        PixKeyJpaEntity entity = toEntity(pixKey);
        PixKeyJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PixKey> findByKeyValue(String keyValue) {
        return jpaRepository.findByKeyValue(keyValue)
                .map(this::toDomain);
    }

    @Override
    public Optional<PixKey> findByWalletId(UUID walletId) {
        return jpaRepository.findByWalletId(walletId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByKeyValue(String keyValue) {
        return jpaRepository.existsByKeyValue(keyValue);
    }

    private PixKeyJpaEntity toEntity(PixKey pixKey) {
        PixKeyJpaEntity entity = new PixKeyJpaEntity();
        entity.setId(pixKey.getId());
        entity.setWalletId(pixKey.getWalletId());
        entity.setKeyValue(pixKey.getKeyValue());
        entity.setKeyType(pixKey.getKeyType().name());
        entity.setCreatedAt(pixKey.getCreatedAt());
        return entity;
    }

    private PixKey toDomain(PixKeyJpaEntity entity) {
        PixKey pixKey = new PixKey();
        pixKey.setId(entity.getId());
        pixKey.setWalletId(entity.getWalletId());
        pixKey.setKeyValue(entity.getKeyValue());
        pixKey.setKeyType(PixKeyType.valueOf(entity.getKeyType()));
        pixKey.setCreatedAt(entity.getCreatedAt());
        return pixKey;
    }
}



