package com.pixservice.domain.pix;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class PixWebhookEvent {
    private UUID id;
    private String eventId;
    private String endToEndId;
    private PixWebhookEventType eventType;
    private LocalDateTime occurredAt;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;

    public PixWebhookEvent() {}

    public PixWebhookEvent(String eventId, String endToEndId, PixWebhookEventType eventType, LocalDateTime occurredAt) {
        this.eventId = eventId;
        this.endToEndId = endToEndId;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
    }

    public void markAsProcessed() {
        this.processedAt = LocalDateTime.now();
    }

    public boolean isProcessed() {
        return this.processedAt != null;
    }
}



