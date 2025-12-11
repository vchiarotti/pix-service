package com.pixservice.infrastructure.persistence.repository;

import com.pixservice.domain.pix.PixWebhookEvent;
import com.pixservice.domain.pix.PixWebhookEventType;
import com.pixservice.domain.pix.repository.PixWebhookEventRepository;
import com.pixservice.infrastructure.persistence.jpa.PixWebhookEventJpaEntity;
import com.pixservice.infrastructure.persistence.jpa.PixWebhookEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PixWebhookEventRepositoryImpl implements PixWebhookEventRepository {

    private final PixWebhookEventJpaRepository jpaRepository;

    @Override
    public PixWebhookEvent save(PixWebhookEvent event) {
        PixWebhookEventJpaEntity entity = toEntity(event);
        PixWebhookEventJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PixWebhookEvent> findByEventId(String eventId) {
        return jpaRepository.findByEventId(eventId)
                .map(this::toDomain);
    }

    @Override
    public List<PixWebhookEvent> findByEndToEndId(String endToEndId) {
        return jpaRepository.findByEndToEndIdOrderByOccurredAtAsc(endToEndId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private PixWebhookEventJpaEntity toEntity(PixWebhookEvent event) {
        PixWebhookEventJpaEntity entity = new PixWebhookEventJpaEntity();
        entity.setId(event.getId());
        entity.setEventId(event.getEventId());
        entity.setEndToEndId(event.getEndToEndId());
        entity.setEventType(event.getEventType().name());
        entity.setOccurredAt(event.getOccurredAt());
        entity.setProcessedAt(event.getProcessedAt());
        entity.setCreatedAt(event.getCreatedAt());
        return entity;
    }

    private PixWebhookEvent toDomain(PixWebhookEventJpaEntity entity) {
        PixWebhookEvent event = new PixWebhookEvent();
        event.setId(entity.getId());
        event.setEventId(entity.getEventId());
        event.setEndToEndId(entity.getEndToEndId());
        event.setEventType(PixWebhookEventType.valueOf(entity.getEventType()));
        event.setOccurredAt(entity.getOccurredAt());
        event.setProcessedAt(entity.getProcessedAt());
        event.setCreatedAt(entity.getCreatedAt());
        return event;
    }
}



