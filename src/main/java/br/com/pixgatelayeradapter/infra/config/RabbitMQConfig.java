package br.com.pixgatelayeradapter.infra.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConfig.class);

    public static final String TRANSACTION_QUEUE = "transaction.process";
    public static final String TRANSACTION_EXCHANGE = "transaction.exchange";
    public static final String TRANSACTION_ROUTING_KEY = "transaction.process";

    @Bean
    public Queue transactionQueue() {
        return QueueBuilder
            .durable(TRANSACTION_QUEUE)
            .build();
    }

    @Bean
    public DirectExchange transactionExchange() {
        return new DirectExchange(TRANSACTION_EXCHANGE, true, false);
    }

    @Bean
    public Binding transactionBinding(
        Queue transactionQueue,
        DirectExchange transactionExchange
    ) {
        return BindingBuilder
            .bind(transactionQueue)
            .to(transactionExchange)
            .with(TRANSACTION_ROUTING_KEY);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);

        template.setReturnsCallback(returned ->
            logger.error(
                "Mensagem não roteada. Exchange: {}, RoutingKey: {}",
                returned.getExchange(),
                returned.getRoutingKey()
            )
        );

        return template;
    }
}
