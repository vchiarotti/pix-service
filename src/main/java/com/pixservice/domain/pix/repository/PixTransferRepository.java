package com.pixservice.domain.pix.repository;

import com.pixservice.domain.pix.PixTransfer;

import java.util.Optional;
import java.util.UUID;

public interface PixTransferRepository {
    PixTransfer save(PixTransfer pixTransfer);
    Optional<PixTransfer> findByEndToEndId(String endToEndId);
    Optional<PixTransfer> findById(UUID id);
}



