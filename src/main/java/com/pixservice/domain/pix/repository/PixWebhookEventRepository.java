package com.pixservice.domain.pix.repository;

import com.pixservice.domain.pix.PixWebhookEvent;

import java.util.List;
import java.util.Optional;

public interface PixWebhookEventRepository {
    PixWebhookEvent save(PixWebhookEvent event);
    Optional<PixWebhookEvent> findByEventId(String eventId);
    List<PixWebhookEvent> findByEndToEndId(String endToEndId);
}



