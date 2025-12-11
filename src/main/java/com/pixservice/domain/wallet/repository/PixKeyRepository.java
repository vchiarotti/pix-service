package com.pixservice.domain.wallet.repository;

import com.pixservice.domain.wallet.PixKey;

import java.util.Optional;
import java.util.UUID;

public interface PixKeyRepository {
    PixKey save(PixKey pixKey);
    Optional<PixKey> findByKeyValue(String keyValue);
    Optional<PixKey> findByWalletId(UUID walletId);
    boolean existsByKeyValue(String keyValue);
}



