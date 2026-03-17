package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.exceptions.IdempotencyLockException;
import br.com.pixgatelayeradapter.exceptions.TransactionNotFoundException;
import br.com.pixgatelayeradapter.exceptions.TransferInterruptedException;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.requests.PixTransferRequest;
import br.com.pixgatelayeradapter.services.impl.PixTransferServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PixTransferServiceImplTest {
    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLock lock;

    @Mock
    private TransactionService transactionService;

    @Mock
    private OutboxEventRepository outboxEventRepository;

    @InjectMocks
    private PixTransferServiceImpl service;

    private PixTransferRequest request;

    @BeforeEach
    void setup() {
        request = new PixTransferRequest(
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                "12345678900",
                "payment",
                "98765432100"
        );
    }

    @Test
    void shouldCreateNewTransaction() throws Exception {

        UUID correlationId = UUID.randomUUID();

        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(anyLong(), anyLong(), any())).thenReturn(true);
        when(lock.isHeldByCurrentThread()).thenReturn(true);

        when(transactionService.findByIdOrIdempotencyKey(any(), any()))
                .thenReturn(Optional.empty());

        Transaction saved = new Transaction();
        when(transactionService.save(any())).thenReturn(saved);

        Transaction result = service.initiateTransfer(request, correlationId);

        assertNotNull(result);

        verify(transactionService).save(any());
        verify(outboxEventRepository).save(any());
        verify(lock).unlock();
    }

    @Test
    void shouldReturnExistingTransaction() throws Exception {

        UUID correlationId = UUID.randomUUID();

        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(anyLong(), anyLong(), any())).thenReturn(true);

        Transaction existing = new Transaction();

        when(transactionService.findByIdOrIdempotencyKey(any(), any()))
                .thenReturn(Optional.of(existing));

        Transaction result = service.initiateTransfer(request, correlationId);

        assertEquals(existing, result);

        verify(transactionService, never()).save(any());
        verify(outboxEventRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenLockNotAcquired() throws Exception {

        UUID correlationId = UUID.randomUUID();

        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(anyLong(), anyLong(), any())).thenReturn(false);

        assertThrows(
                IdempotencyLockException.class,
                () -> service.initiateTransfer(request, correlationId)
        );
    }

    @Test
    void shouldThrowTransferInterruptedException() throws Exception {

        UUID correlationId = UUID.randomUUID();

        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(anyLong(), anyLong(), any()))
                .thenThrow(new InterruptedException());

        assertThrows(
                TransferInterruptedException.class,
                () -> service.initiateTransfer(request, correlationId)
        );
    }

    @Test
    void shouldReturnTransactionStatus() throws Exception {

        UUID transactionId = UUID.randomUUID();
        Transaction transaction = new Transaction();

        when(transactionService.findById(transactionId))
                .thenReturn(Optional.of(transaction));

        Transaction result = service.getTransactionStatus(transactionId);

        assertEquals(transaction, result);
    }

    @Test
    void shouldThrowTransactionNotFound() {

        UUID transactionId = UUID.randomUUID();

        when(transactionService.findById(transactionId))
                .thenReturn(Optional.empty());

        assertThrows(
                TransactionNotFoundException.class,
                () -> service.getTransactionStatus(transactionId)
        );
    }
}
