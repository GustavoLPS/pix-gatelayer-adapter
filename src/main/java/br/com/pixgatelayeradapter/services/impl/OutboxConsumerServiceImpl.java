package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.configs.RabbitMQConfig;
import br.com.pixgatelayeradapter.services.OutboxConsumerService;
import br.com.pixgatelayeradapter.services.OutboxProcessorService;
import com.jayway.jsonpath.JsonPath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OutboxConsumerServiceImpl implements OutboxConsumerService {
    private final OutboxProcessorService outboxProcessorService;

    public OutboxConsumerServiceImpl(OutboxProcessorService outboxProcessorService) {
        this.outboxProcessorService = outboxProcessorService;
    }

    @Override
    @RabbitListener(queues = RabbitMQConfig.TRANSACTION_QUEUE)
    public void consume(String payload) throws Exception {
        String transactionId =
                JsonPath.read(payload, "$.transactionId");
        outboxProcessorService.process(UUID.fromString(transactionId));
    }
}
