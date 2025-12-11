package com.pixservice.domain.wallet.repository;

import com.pixservice.domain.wallet.Wallet;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {
    Wallet save(Wallet wallet);
    Optional<Wallet> findById(UUID id);
    Optional<Wallet> findByIdWithLock(UUID id);
    Optional<Wallet> findByUserId(String userId);
    boolean existsById(UUID id);
}



