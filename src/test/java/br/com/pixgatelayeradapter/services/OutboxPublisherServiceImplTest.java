package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.infra.config.RabbitMQConfig;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.services.impl.OutboxPublisherServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OutboxPublisherServiceImplTest {
    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private OutboxEventService outboxEventService;

    @InjectMocks
    private OutboxPublisherServiceImpl service;

    @Test
    void shouldPublishEvents() {

        OutboxEvent event = new OutboxEvent();
        event.setId(UUID.randomUUID());
        event.setTransactionId(UUID.randomUUID());
        event.setPayload("{\"transactionId\":\"123\"}");

        List<OutboxEvent> events = List.of(event);

        when(outboxEventService.findTop100PublishedFalse())
                .thenReturn(events);

        service.publish();

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.TRANSACTION_EXCHANGE),
                eq(RabbitMQConfig.TRANSACTION_ROUTING_KEY),
                eq(event.getPayload()),
                any(),
                any()
        );
    }

    @Test
    void shouldPublishAllEvents() {

        OutboxEvent event1 = new OutboxEvent();
        event1.setId(UUID.randomUUID());
        event1.setTransactionId(UUID.randomUUID());
        event1.setPayload("payload1");

        OutboxEvent event2 = new OutboxEvent();
        event2.setId(UUID.randomUUID());
        event2.setTransactionId(UUID.randomUUID());
        event2.setPayload("payload2");

        when(outboxEventService.findTop100PublishedFalse())
                .thenReturn(List.of(event1, event2));

        service.publish();

        verify(rabbitTemplate, times(2))
                .convertAndSend(any(), any(), any(), any(), any());
    }

    @Test
    void shouldNotPublishWhenNoEvents() {
        when(outboxEventService.findTop100PublishedFalse())
                .thenReturn(List.of());

        service.publish();

        verify(rabbitTemplate, never())
                .convertAndSend(any(), any(), any(), any(), any());
    }

    @Test
    void shouldHandleExceptionWhenPublishing() {

        OutboxEvent event = new OutboxEvent();
        event.setId(UUID.randomUUID());
        event.setTransactionId(UUID.randomUUID());
        event.setPayload("payload");

        when(outboxEventService.findTop100PublishedFalse())
                .thenReturn(List.of(event));

        doThrow(new RuntimeException("Rabbit error"))
                .when(rabbitTemplate)
                .convertAndSend(any(), any(), any(), any(), any());

        assertDoesNotThrow(() -> service.publish());
    }
}
