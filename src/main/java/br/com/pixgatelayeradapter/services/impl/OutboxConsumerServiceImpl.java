package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.infra.config.RabbitMQConfig;
import br.com.pixgatelayeradapter.services.OutboxConsumerService;
import br.com.pixgatelayeradapter.services.OutboxProcessorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OutboxConsumerServiceImpl implements OutboxConsumerService {
    private static final Logger logger = LoggerFactory.getLogger(OutboxConsumerServiceImpl.class);

    private final OutboxProcessorService outboxProcessorService;

    public OutboxConsumerServiceImpl(OutboxProcessorService outboxProcessorService) {
        this.outboxProcessorService = outboxProcessorService;
    }

    @Override
    @RabbitListener(queues = RabbitMQConfig.TRANSACTION_QUEUE)
    public void consume(
        @Header("transactionId") UUID transactionId
    ) {
        logger.info("Received transactionId={}", transactionId);
        try {
            logger.info("Start processing transactionId={}", transactionId);
            outboxProcessorService.process(transactionId);
            logger.info("Finished processing transactionId={}", transactionId);
        } catch (Exception e) {
            logger.error(
                    "Error processing transactionId={} thread={}",
                    transactionId,
                    Thread.currentThread().getName()
            );
            throw new RuntimeException(e);
        }
    }
}
