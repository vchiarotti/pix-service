package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.WalletRepository;
import com.pixservice.infrastructure.persistence.jpa.WalletJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.WalletJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class WalletRepositoryImpl implements WalletRepository {

    private final WalletJpaRepository jpaRepository;

    @Override
    public Wallet save(Wallet wallet) {
        WalletJpaEntity entity = toEntity(wallet);
        WalletJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Wallet> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<Wallet> findByIdWithLock(UUID id) {
        return jpaRepository.findByIdWithLock(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<Wallet> findByUserId(String userId) {
        return jpaRepository.findByUserId(userId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    private WalletJpaEntity toEntity(Wallet wallet) {
        WalletJpaEntity entity = new WalletJpaEntity();
        entity.setId(wallet.getId());
        entity.setUserId(wallet.getUserId());
        entity.setBalance(wallet.getBalance());
        entity.setVersion(wallet.getVersion());
        entity.setCreatedAt(wallet.getCreatedAt());
        entity.setUpdatedAt(wallet.getUpdatedAt());
        return entity;
    }

    private Wallet toDomain(WalletJpaEntity entity) {
        Wallet wallet = new Wallet();
        wallet.setId(entity.getId());
        wallet.setUserId(entity.getUserId());
        wallet.setBalance(entity.getBalance());
        wallet.setVersion(entity.getVersion());
        wallet.setCreatedAt(entity.getCreatedAt());
        wallet.setUpdatedAt(entity.getUpdatedAt());
        return wallet;
    }
}



