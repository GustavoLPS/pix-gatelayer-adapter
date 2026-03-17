package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.configs.RabbitMQConfig;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.services.OutboxEventService;
import br.com.pixgatelayeradapter.services.OutboxPublisherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OutboxPublisherServiceImpl implements OutboxPublisherService {
    private static final Logger logger = LoggerFactory.getLogger(OutboxPublisherServiceImpl.class);

    private final RabbitTemplate rabbitTemplate;
    private final OutboxEventService outboxEventService;

    public OutboxPublisherServiceImpl(
            RabbitTemplate rabbitTemplate,
            OutboxEventService outboxEventService
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.outboxEventService = outboxEventService;
    }

    @Override
    @Scheduled(fixedDelay = 1000)
    public void publish() {
        List<OutboxEvent> events = outboxEventService.findTop100PublishedFalse();

        for (OutboxEvent event : events) {
            publishEvent(event);
        }
    }

    private void publishEvent(OutboxEvent event) {
        try {
            CorrelationData correlation =
                new CorrelationData(event.getId().toString());

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.TRANSACTION_EXCHANGE,
                RabbitMQConfig.TRANSACTION_ROUTING_KEY,
                event.getPayload(),
                message -> {
                    message.getMessageProperties()
                        .setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    message.getMessageProperties()
                        .setHeader("eventId", event.getId());
                    message.getMessageProperties()
                        .setHeader("transactionId", event.getTransactionId());
                    return message;
                },
                correlation
            );

            logger.info(
                "Publishing eventId={} transactionId={} exchange={} routingKey={}",
                event.getId(),
                event.getTransactionId(),
                RabbitMQConfig.TRANSACTION_EXCHANGE,
                RabbitMQConfig.TRANSACTION_ROUTING_KEY
            );
        } catch (Exception e) {
            logger.error(
                "Failed to publish eventId={} transactionId={} payload={}",
                event.getId(),
                event.getTransactionId(),
                event.getPayload(),
                e
            );
        }
    }
}
