package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.pix.PixTransfer;
import com.pixservice.domain.pix.PixTransferStatus;
import com.pixservice.domain.pix.repository.PixTransferRepository;
import com.pixservice.infrastructure.persistence.jpa.PixTransferJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.PixTransferJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PixTransferRepositoryImpl implements PixTransferRepository {

    private final PixTransferJpaRepository jpaRepository;

    @Override
    public PixTransfer save(PixTransfer pixTransfer) {
        PixTransferJpaEntity entity = toEntity(pixTransfer);
        PixTransferJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PixTransfer> findByEndToEndId(String endToEndId) {
        return jpaRepository.findByEndToEndId(endToEndId)
                .map(this::toDomain);
    }

    @Override
    public Optional<PixTransfer> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    private PixTransferJpaEntity toEntity(PixTransfer pixTransfer) {
        PixTransferJpaEntity entity = new PixTransferJpaEntity();
        entity.setId(pixTransfer.getId());
        entity.setEndToEndId(pixTransfer.getEndToEndId());
        entity.setFromWalletId(pixTransfer.getFromWalletId());
        entity.setToWalletId(pixTransfer.getToWalletId());
        entity.setAmount(pixTransfer.getAmount());
        entity.setStatus(pixTransfer.getStatus().name());
        entity.setCreatedAt(pixTransfer.getCreatedAt());
        entity.setUpdatedAt(pixTransfer.getUpdatedAt());
        return entity;
    }

    private PixTransfer toDomain(PixTransferJpaEntity entity) {
        PixTransfer pixTransfer = new PixTransfer();
        pixTransfer.setId(entity.getId());
        pixTransfer.setEndToEndId(entity.getEndToEndId());
        pixTransfer.setFromWalletId(entity.getFromWalletId());
        pixTransfer.setToWalletId(entity.getToWalletId());
        pixTransfer.setAmount(entity.getAmount());
        pixTransfer.setStatus(PixTransferStatus.valueOf(entity.getStatus()));
        pixTransfer.setCreatedAt(entity.getCreatedAt());
        pixTransfer.setUpdatedAt(entity.getUpdatedAt());
        return pixTransfer;
    }
}



