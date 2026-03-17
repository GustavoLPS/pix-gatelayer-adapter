package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.services.impl.RabbitPublisherConfirmServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RabbitPublisherConfirmServiceImplTest {
    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private OutboxEventRepository outboxEventRepository;

    @InjectMocks
    private RabbitPublisherConfirmServiceImpl service;

    @Test
    void shouldMarkEventPublishedWhenAckTrue() {
        ArgumentCaptor<RabbitTemplate.ConfirmCallback> captor =
                ArgumentCaptor.forClass(RabbitTemplate.ConfirmCallback.class);

        service.setupConfirmCallback();

        verify(rabbitTemplate).setConfirmCallback(captor.capture());

        RabbitTemplate.ConfirmCallback callback = captor.getValue();

        UUID eventId = UUID.randomUUID();

        CorrelationData correlationData =
                new CorrelationData(eventId.toString());

        callback.confirm(correlationData, true, null);

        verify(outboxEventRepository).markPublished(eventId);
    }

    @Test
    void shouldNotMarkPublishedWhenAckFalse() {
        ArgumentCaptor<RabbitTemplate.ConfirmCallback> captor =
                ArgumentCaptor.forClass(RabbitTemplate.ConfirmCallback.class);

        service.setupConfirmCallback();

        verify(rabbitTemplate).setConfirmCallback(captor.capture());

        RabbitTemplate.ConfirmCallback callback = captor.getValue();

        UUID eventId = UUID.randomUUID();

        CorrelationData correlationData =
                new CorrelationData(eventId.toString());

        callback.confirm(correlationData, false, "broker error");

        verify(outboxEventRepository, never())
                .markPublished(any());
    }

    @Test
    void shouldIgnoreWhenCorrelationDataIsNull() {
        ArgumentCaptor<RabbitTemplate.ConfirmCallback> captor =
                ArgumentCaptor.forClass(RabbitTemplate.ConfirmCallback.class);

        service.setupConfirmCallback();

        verify(rabbitTemplate).setConfirmCallback(captor.capture());

        RabbitTemplate.ConfirmCallback callback = captor.getValue();

        callback.confirm(null, true, null);

        verify(outboxEventRepository, never())
                .markPublished(any());
    }

    @Test
    void shouldHandleRepositoryException() {
        ArgumentCaptor<RabbitTemplate.ConfirmCallback> captor =
                ArgumentCaptor.forClass(RabbitTemplate.ConfirmCallback.class);

        service.setupConfirmCallback();

        verify(rabbitTemplate).setConfirmCallback(captor.capture());

        RabbitTemplate.ConfirmCallback callback = captor.getValue();

        UUID eventId = UUID.randomUUID();

        CorrelationData correlationData =
                new CorrelationData(eventId.toString());

        doThrow(new RuntimeException("db error"))
                .when(outboxEventRepository)
                .markPublished(eventId);

        assertDoesNotThrow(() ->
                callback.confirm(correlationData, true, null));
    }
}
