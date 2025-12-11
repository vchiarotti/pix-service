package com.pixservice.application.wallet;

import com.pixservice.application.dto.CreateWalletRequest;
import com.pixservice.domain.wallet.Wallet;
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
public class CreateWalletUseCase {

    private final WalletRepository walletRepository;

    @Transactional
    public Wallet execute(CreateWalletRequest request) {
        MDC.put("userId", request.getUserId());
        log.info("Criando carteira para usuário: {}", request.getUserId());

        Wallet wallet = new Wallet(request.getUserId());
        Wallet saved = walletRepository.save(wallet);

        MDC.put("walletId", saved.getId().toString());
        log.info("Carteira criada com sucesso. ID: {}", saved.getId());

        MDC.clear();
        return saved;
    }
}



