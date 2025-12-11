package com.pixservice.infrastructure.logging;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry meterRegistry;

    public void incrementPixTransferCreated() {
        Counter.builder("pix.transfer.created")
                .description("Total de transferências Pix criadas")
                .register(meterRegistry)
                .increment();
    }

    public void incrementPixTransferConfirmed() {
        Counter.builder("pix.transfer.confirmed")
                .description("Total de transferências Pix confirmadas")
                .register(meterRegistry)
                .increment();
    }

    public void incrementPixTransferRejected() {
        Counter.builder("pix.transfer.rejected")
                .description("Total de transferências Pix rejeitadas")
                .register(meterRegistry)
                .increment();
    }

    public void incrementWebhookReceived() {
        Counter.builder("pix.webhook.received")
                .description("Total de webhooks recebidos")
                .register(meterRegistry)
                .increment();
    }

    public void incrementWebhookDuplicate() {
        Counter.builder("pix.webhook.duplicate")
                .description("Total de webhooks duplicados detectados")
                .register(meterRegistry)
                .increment();
    }

    public void incrementConcurrencyConflict() {
        Counter.builder("pix.concurrency.conflict")
                .description("Total de conflitos de concorrência detectados")
                .register(meterRegistry)
                .increment();
    }

    public Timer.Sample startPixTransferTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordPixTransferTime(Timer.Sample sample) {
        sample.stop(Timer.builder("pix.transfer.duration")
                .description("Tempo de processamento de transferência Pix")
                .register(meterRegistry));
    }

    public Timer.Sample startWebhookTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordWebhookTime(Timer.Sample sample) {
        sample.stop(Timer.builder("pix.webhook.duration")
                .description("Tempo de processamento de webhook")
                .register(meterRegistry));
    }
}



