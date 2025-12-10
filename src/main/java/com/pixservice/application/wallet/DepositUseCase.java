package com.pixservice.application.wallet;

import com.pixservice.application.dto.DepositRequest;
import com.pixservice.domain.transaction.Transaction;
import com.pixservice.domain.transaction.TransactionType;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.WalletRepository;
import com.pixservice.infrastructure.logging.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepositUseCase {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final MetricsService metricsService;

    @Transactional
    @Retryable(retryFor = {OptimisticLockingFailureException.class},
               maxAttempts = 3, backoff = @Backoff(delay = 100))
    public Wallet execute(UUID walletId, DepositRequest request) {
        try {
            MDC.put("walletId", walletId.toString());
            MDC.put("amount", request.getAmount().toString());
            log.info("Processando depósito de {}", request.getAmount());

        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Carteira não encontrada"));

        wallet.credit(request.getAmount());
        Wallet saved = walletRepository.save(wallet);

            Transaction transaction = new Transaction(walletId, TransactionType.DEPOSIT, request.getAmount());
            transactionRepository.save(transaction);

            log.info("Depósito realizado com sucesso. Novo saldo: {}", saved.getBalance());
            MDC.clear();
            return saved;
        } catch (OptimisticLockingFailureException e) {
            metricsService.incrementConcurrencyConflict();
            log.warn("Conflito de concorrência detectado no depósito. Tentando novamente...");
            throw e;
        }
    }
}

