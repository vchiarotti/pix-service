package com.pixservice.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PixWebhookEventJpaRepository extends JpaRepository<PixWebhookEventJpaEntity, java.util.UUID> {
    Optional<PixWebhookEventJpaEntity> findByEventId(String eventId);
    List<PixWebhookEventJpaEntity> findByEndToEndIdOrderByOccurredAtAsc(String endToEndId);
}



