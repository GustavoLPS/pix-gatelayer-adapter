package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.TransactionRepository;
import br.com.pixgatelayeradapter.services.impl.TransactionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceImplTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private OutboxEventService outboxEventService;

    @InjectMocks
    private TransactionServiceImpl service;

    @Test
    void shouldMarkTransactionAsProcessing() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setStatus(TransactionStatusEnum.PENDING);
        transaction.setCorrelationId(UUID.randomUUID());

        OutboxEvent event = new OutboxEvent();

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        when(outboxEventService.findByTransactionId(transactionId))
                .thenReturn(Optional.of(event));

        Transaction result = service.markTransactionProcessing(transactionId);

        assertNotNull(result);
        assertEquals(TransactionStatusEnum.PROCESSING, transaction.getStatus());
        assertEquals(EventTypeEnum.PROCESSING, event.getEventType());

        verify(transactionRepository).updateStatus(transaction);
        verify(outboxEventService).updateEventType(event);
    }

    @Test
    void shouldThrowWhenOutboxEventNotFoundOnMarkProcessing() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setStatus(TransactionStatusEnum.PENDING);
        transaction.setCorrelationId(UUID.randomUUID());

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        when(outboxEventService.findByTransactionId(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.markTransactionProcessing(transactionId));

        verify(transactionRepository).updateStatus(transaction);
    }

    @Test
    void shouldReturnNullWhenTransactionNotFound() {
        UUID transactionId = UUID.randomUUID();

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.empty());

        Transaction result = service.markTransactionProcessing(transactionId);

        assertNull(result);
    }

    @Test
    void shouldReturnNullWhenTransactionNotPending() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setStatus(TransactionStatusEnum.SUCCESS);

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        Transaction result = service.markTransactionProcessing(transactionId);

        assertNull(result);

        verify(transactionRepository, never()).updateStatus(any());
    }

    @Test
    void shouldFinishTransactionWithSuccess() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        OutboxEvent event = new OutboxEvent();

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        when(outboxEventService.findByTransactionId(transactionId))
                .thenReturn(Optional.of(event));

        service.finishProcessing(transactionId, "SUCCESS");

        assertEquals(TransactionStatusEnum.SUCCESS, transaction.getStatus());
        assertEquals(EventTypeEnum.SUCCESS, event.getEventType());

        verify(transactionRepository).updateStatus(transaction);
        verify(outboxEventService).updateEventType(event);
    }

    @Test
    void shouldFinishTransactionWithFail() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        OutboxEvent event = new OutboxEvent();

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        when(outboxEventService.findByTransactionId(transactionId))
                .thenReturn(Optional.of(event));

        service.finishProcessing(transactionId, "ERROR");

        assertEquals(TransactionStatusEnum.FAIL, transaction.getStatus());
        assertEquals(EventTypeEnum.FAIL, event.getEventType());
    }

    @Test
    void shouldThrowWhenOutboxEventNotFoundOnFinish() {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        when(outboxEventService.findByTransactionId(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.finishProcessing(transactionId, "SUCCESS"));
    }

    @Test
    void shouldThrowWhenTransactionNotFoundOnFinish() {
        UUID transactionId = UUID.randomUUID();

        when(transactionRepository.findById(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.finishProcessing(transactionId, "SUCCESS"));
    }
}
