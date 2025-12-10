package com.pixservice.application.pix;

import com.pixservice.application.dto.WebhookRequest;
import com.pixservice.domain.pix.PixTransfer;
import com.pixservice.domain.pix.PixTransferStatus;
import com.pixservice.domain.pix.PixWebhookEvent;
import com.pixservice.domain.pix.PixWebhookEventType;
import com.pixservice.domain.pix.repository.PixTransferRepository;
import com.pixservice.domain.pix.repository.PixWebhookEventRepository;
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

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessWebhookUseCase {

    private final PixWebhookEventRepository webhookEventRepository;
    private final PixTransferRepository pixTransferRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final MetricsService metricsService;

    @Transactional
    @Retryable(retryFor = {OptimisticLockingFailureException.class},
               maxAttempts = 3, backoff = @Backoff(delay = 100))
    public void execute(WebhookRequest request) {
        try {
            io.micrometer.core.instrument.Timer.Sample timer = metricsService.startWebhookTimer();
            MDC.put("eventId", request.getEventId());
            MDC.put("endToEndId", request.getEndToEndId());
            MDC.put("eventType", request.getEventType().name());
            log.info("Processando webhook evento: {} para transferência {}", request.getEventId(), request.getEndToEndId());
            metricsService.incrementWebhookReceived();

            if (webhookEventRepository.findByEventId(request.getEventId()).isPresent()) {
                metricsService.incrementWebhookDuplicate();
                log.info("Evento já processado anteriormente. Ignorando duplicata.");
                MDC.clear();
                return;
            }

            PixTransfer pixTransfer = pixTransferRepository.findByEndToEndId(request.getEndToEndId())
                    .orElseThrow(() -> new IllegalArgumentException("Transferência não encontrada"));

            if (pixTransfer.isFinalStatus()) {
                log.warn("Transferência já está em estado final: {}. Registrando evento mas não processando.", pixTransfer.getStatus());
                PixWebhookEvent event = new PixWebhookEvent(
                        request.getEventId(),
                        request.getEndToEndId(),
                        request.getEventType(),
                        request.getOccurredAt());
                event.markAsProcessed();
                webhookEventRepository.save(event);
                MDC.clear();
                return;
            }

            List<PixWebhookEvent> previousEvents = webhookEventRepository.findByEndToEndId(request.getEndToEndId());
            boolean hasLaterProcessedEvent = previousEvents.stream()
                    .anyMatch(e -> e.getOccurredAt().isAfter(request.getOccurredAt()) && e.isProcessed());

            if (hasLaterProcessedEvent) {
                log.warn("Evento recebido fora de ordem. Já existe evento posterior processado. Ignorando.");
                PixWebhookEvent event = new PixWebhookEvent(
                        request.getEventId(),
                        request.getEndToEndId(),
                        request.getEventType(),
                        request.getOccurredAt());
                event.markAsProcessed();
                webhookEventRepository.save(event);
                MDC.clear();
                return;
            }

            if (request.getEventType() == PixWebhookEventType.CONFIRMED) {
                processConfirmed(pixTransfer);
                metricsService.incrementPixTransferConfirmed();
            } else if (request.getEventType() == PixWebhookEventType.REJECTED) {
                processRejected(pixTransfer);
                metricsService.incrementPixTransferRejected();
            }

            pixTransfer = pixTransferRepository.save(pixTransfer);

            PixWebhookEvent event = new PixWebhookEvent(
                    request.getEventId(),
                    request.getEndToEndId(),
                    request.getEventType(),
                    request.getOccurredAt());
            event.markAsProcessed();
            webhookEventRepository.save(event);

            metricsService.recordWebhookTime(timer);
            log.info("Webhook processado com sucesso. Novo status: {}", pixTransfer.getStatus());
            MDC.clear();
        } catch (OptimisticLockingFailureException e) {
            metricsService.incrementConcurrencyConflict();
            log.warn("Conflito de concorrência detectado no webhook. Tentando novamente...");
            throw e;
        }
    }

    private void processConfirmed(PixTransfer pixTransfer) {
        log.info("Processando confirmação da transferência {}", pixTransfer.getEndToEndId());
        
        if (pixTransfer.getStatus() == PixTransferStatus.CONFIRMED) {
            return;
        }

        if (pixTransfer.getStatus() == PixTransferStatus.REJECTED) {
            log.warn("Tentativa de confirmar transferência já rejeitada. Ignorando.");
            return;
        }

        pixTransfer.confirm();
    }

    private void processRejected(PixTransfer pixTransfer) {
        log.info("Processando rejeição da transferência {}", pixTransfer.getEndToEndId());
        
        if (pixTransfer.getStatus() == PixTransferStatus.REJECTED) {
            return;
        }

        if (pixTransfer.getStatus() == PixTransferStatus.CONFIRMED) {
            log.warn("Revertendo transferência confirmada devido a rejeição posterior.");
            revertTransfer(pixTransfer);
        }

        pixTransfer.reject();
    }

    private void revertTransfer(PixTransfer pixTransfer) {
        Wallet fromWallet = walletRepository.findByIdWithLock(pixTransfer.getFromWalletId())
                .orElseThrow(() -> new IllegalStateException("Carteira de origem não encontrada"));
        
        Wallet toWallet = walletRepository.findByIdWithLock(pixTransfer.getToWalletId())
                .orElseThrow(() -> new IllegalStateException("Carteira de destino não encontrada"));

        fromWallet.credit(pixTransfer.getAmount());
        toWallet.debit(pixTransfer.getAmount());

        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        Transaction creditTransaction = new Transaction(
                fromWallet.getId(), TransactionType.PIX_TRANSFER_IN, pixTransfer.getAmount(), pixTransfer.getId());
        Transaction debitTransaction = new Transaction(
                toWallet.getId(), TransactionType.PIX_TRANSFER_OUT, pixTransfer.getAmount(), pixTransfer.getId());

        transactionRepository.save(creditTransaction);
        transactionRepository.save(debitTransaction);

        log.info("Transferência revertida com sucesso");
    }
}

