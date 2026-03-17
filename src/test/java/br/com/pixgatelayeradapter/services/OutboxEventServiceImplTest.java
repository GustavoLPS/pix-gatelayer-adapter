package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.services.impl.OutboxEventServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OutboxEventServiceImplTest {
    @Mock
    private OutboxEventRepository repository;

    @InjectMocks
    private OutboxEventServiceImpl service;

    @Test
    void shouldReturnTop100NotPublishedEvents() {
        List<OutboxEvent> events = List.of(new OutboxEvent(), new OutboxEvent());

        when(repository.findTop100PublishedFalse())
                .thenReturn(events);

        List<OutboxEvent> result = service.findTop100PublishedFalse();

        assertEquals(2, result.size());
        verify(repository).findTop100PublishedFalse();
    }

    @Test
    void shouldFindByTransactionId() {
        UUID transactionId = UUID.randomUUID();
        OutboxEvent event = new OutboxEvent();

        when(repository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(event));

        Optional<OutboxEvent> result = service.findByTransactionId(transactionId);

        assertTrue(result.isPresent());
        verify(repository).findByTransactionId(transactionId);
    }

    @Test
    void shouldReturnEmptyWhenEventNotFound() {
        UUID transactionId = UUID.randomUUID();

        when(repository.findByTransactionId(transactionId))
                .thenReturn(Optional.empty());

        Optional<OutboxEvent> result = service.findByTransactionId(transactionId);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUpdateEventType() {
        OutboxEvent event = new OutboxEvent();

        when(repository.updateEventType(event))
                .thenReturn(1);

        Integer result = service.updateEventType(event);

        assertEquals(1, result);
        verify(repository).updateEventType(event);
    }
}
