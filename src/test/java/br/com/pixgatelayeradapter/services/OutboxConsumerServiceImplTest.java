package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.services.impl.OutboxConsumerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OutboxConsumerServiceImplTest {
    @Mock
    private OutboxProcessorService outboxProcessorService;

    @InjectMocks
    private OutboxConsumerServiceImpl service;

    @Test
    void shouldProcessTransaction() throws Exception {
        UUID transactionId = UUID.randomUUID();

        service.consume(transactionId);

        verify(outboxProcessorService).process(transactionId);
    }

    @Test
    void shouldThrowRuntimeExceptionWhenProcessingFails() throws Exception {
        UUID transactionId = UUID.randomUUID();

        doThrow(new RuntimeException("processing error"))
                .when(outboxProcessorService)
                .process(transactionId);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.consume(transactionId)
        );

        assertNotNull(exception.getCause());
    }

    @Test
    void shouldCallProcessorOnlyOnce() throws Exception {
        UUID transactionId = UUID.randomUUID();

        service.consume(transactionId);

        verify(outboxProcessorService, times(1))
                .process(transactionId);
    }
}
