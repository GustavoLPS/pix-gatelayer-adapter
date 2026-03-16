package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.services.RabbitPublisherConfirmService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RabbitPublisherConfirmServiceImpl implements RabbitPublisherConfirmService {

    private static final Logger logger = LoggerFactory.getLogger(RabbitPublisherConfirmServiceImpl.class);

    private final RabbitTemplate rabbitTemplate;
    private final OutboxEventRepository outboxEventRepository;

    public RabbitPublisherConfirmServiceImpl(
            RabbitTemplate rabbitTemplate,
            OutboxEventRepository outboxEventRepository
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Override
    @PostConstruct
    public void setupConfirmCallback() {
        rabbitTemplate.setConfirmCallback((
            CorrelationData correlationData,
            boolean ack,
            String cause
        ) -> {
            if (correlationData == null) {
                return;
            }
            UUID eventId = UUID.fromString(correlationData.getId());
            if (ack) {
                outboxEventRepository.markPublished(eventId);
                logger.info("Evento {} publicado com sucesso", eventId);
            } else {
                logger.error(
                    "Falha ao publicar evento {}: {}",
                    eventId,
                    cause
                );
            }
        });
    }
}
