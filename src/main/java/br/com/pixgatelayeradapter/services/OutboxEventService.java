package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.OutboxEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventService {
    List<OutboxEvent> findTop100PublishedFalse();
    Optional<OutboxEvent> findByTransactionId(UUID transactionId);
    Integer updateEventType(OutboxEvent outboxEvent);
}
