package com.pixservice.application.pix;

import com.pixservice.application.dto.PixTransferRequest;
import com.pixservice.application.dto.PixTransferResponse;
import com.pixservice.domain.pix.PixTransfer;
import com.pixservice.domain.pix.PixTransferStatus;
import com.pixservice.domain.pix.repository.PixTransferRepository;
import com.pixservice.domain.transaction.Transaction;
import com.pixservice.domain.transaction.TransactionType;
import com.pixservice.domain.transaction.repository.TransactionRepository;
import com.pixservice.domain.wallet.InsufficientBalanceException;
import com.pixservice.domain.wallet.PixKey;
import com.pixservice.domain.wallet.Wallet;
import com.pixservice.domain.wallet.repository.PixKeyRepository;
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
public class TransferPixUseCase {

    private final WalletRepository walletRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PixTransferRepository pixTransferRepository;
    private final TransactionRepository transactionRepository;
    private final MetricsService metricsService;

    @Transactional
    @Retryable(retryFor = {OptimisticLockingFailureException.class},
               maxAttempts = 3, backoff = @Backoff(delay = 100))
    public PixTransferResponse execute(PixTransferRequest request) {
        try {
            io.micrometer.core.instrument.Timer.Sample timer = metricsService.startPixTransferTimer();
            MDC.put("fromWalletId", request.getFromWalletId().toString());
            MDC.put("toPixKey", request.getToPixKey());
            MDC.put("amount", request.getAmount().toString());
            log.info("Iniciando transferência Pix de {} para chave {}", request.getAmount(), request.getToPixKey());

            Wallet fromWallet = walletRepository.findByIdWithLock(request.getFromWalletId())
                    .orElseThrow(() -> new IllegalArgumentException("Carteira de origem não encontrada"));

            PixKey toPixKey = pixKeyRepository.findByKeyValue(request.getToPixKey())
                    .orElseThrow(() -> new IllegalArgumentException("Chave Pix não encontrada"));

            if (fromWallet.getId().equals(toPixKey.getWalletId())) {
                throw new IllegalArgumentException("Não é possível transferir para a própria carteira");
            }

            Wallet toWallet = walletRepository.findByIdWithLock(toPixKey.getWalletId())
                    .orElseThrow(() -> new IllegalArgumentException("Carteira de destino não encontrada"));

            if (!fromWallet.hasBalance(request.getAmount())) {
                throw new InsufficientBalanceException("Saldo insuficiente para transferência");
            }

            String endToEndId = generateEndToEndId();
            PixTransfer pixTransfer = new PixTransfer(endToEndId, fromWallet.getId(), toWallet.getId(), request.getAmount());
            pixTransfer = pixTransferRepository.save(pixTransfer);

            MDC.put("endToEndId", endToEndId);

            fromWallet.debit(request.getAmount());
            toWallet.credit(request.getAmount());

            walletRepository.save(fromWallet);
            walletRepository.save(toWallet);

            Transaction debitTransaction = new Transaction(
                    fromWallet.getId(), TransactionType.PIX_TRANSFER_OUT, request.getAmount(), pixTransfer.getId());
            Transaction creditTransaction = new Transaction(
                    toWallet.getId(), TransactionType.PIX_TRANSFER_IN, request.getAmount(), pixTransfer.getId());

            transactionRepository.save(debitTransaction);
            transactionRepository.save(creditTransaction);

            metricsService.incrementPixTransferCreated();
            metricsService.recordPixTransferTime(timer);
            log.info("Transferência Pix criada com sucesso. endToEndId: {}", endToEndId);
            MDC.clear();

            return new PixTransferResponse(endToEndId, pixTransfer.getStatus());
        } catch (OptimisticLockingFailureException e) {
            metricsService.incrementConcurrencyConflict();
            log.warn("Conflito de concorrência detectado na transferência. Tentando novamente...");
            throw e;
        }
    }

    private String generateEndToEndId() {
        return "E" + UUID.randomUUID().toString().replace("-", "").substring(0, 31).toUpperCase();
    }
}

