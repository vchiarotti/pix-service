package com.pixservice.application.wallet;

import com.pixservice.application.dto.RegisterPixKeyRequest;
import com.pixservice.domain.wallet.InsufficientBalanceException;
import com.pixservice.domain.wallet.PixKey;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.PixKeyRepository;
import com.pixservice.domain.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegisterPixKeyUseCase {

    private final WalletRepository walletRepository;
    private final PixKeyRepository pixKeyRepository;

    @Transactional
    public PixKey execute(UUID walletId, RegisterPixKeyRequest request) {
        MDC.put("walletId", walletId.toString());
        MDC.put("pixKey", request.getKeyValue());
        log.info("Registrando chave Pix: {} do tipo {}", request.getKeyValue(), request.getKeyType());

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada"));

        if (pixKeyRepository.existsByKeyValue(request.getKeyValue())) {
            throw new IllegalArgumentException("Chave Pix já está em uso");
        }

        PixKey pixKey = new PixKey(walletId, request.getKeyValue(), request.getKeyType());
        PixKey saved = pixKeyRepository.save(pixKey);

        log.info("Chave Pix registrada com sucesso. ID: {}", saved.getId());
        MDC.clear();
        return saved;
    }
}



