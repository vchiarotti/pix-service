package com.pixservice.application.wallet;

import com.pixservice.application.dto.BalanceResponse;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetBalanceUseCase {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public BalanceResponse execute(UUID walletId, LocalDateTime at) {
        MDC.put("walletId", walletId.toString());
        
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada"));

        BigDecimal balance;
        if (at != null) {
            log.info("Consultando saldo histórico até: {}", at);
            balance = transactionRepository.calculateBalanceUntil(walletId, at);
        } else {
            log.info("Consultando saldo atual");
            balance = wallet.getBalance();
        }

        MDC.clear();
        return new BalanceResponse(balance);
    }
}



