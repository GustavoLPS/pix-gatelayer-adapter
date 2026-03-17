package br.com.pixgatelayeradapter.repositories;

import br.com.pixgatelayeradapter.models.OutboxEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventRepository {
    OutboxEvent findById(UUID id);
    OutboxEvent save(OutboxEvent outboxEvent);
    List<OutboxEvent> findTop100PublishedFalse();
    Optional<OutboxEvent> findByTransactionId(UUID transactionId);
    Integer updateEventType(OutboxEvent outboxEvent);
    Integer markPublished(UUID eventId);
    Integer updatePublished(OutboxEvent outboxEvent);
}
