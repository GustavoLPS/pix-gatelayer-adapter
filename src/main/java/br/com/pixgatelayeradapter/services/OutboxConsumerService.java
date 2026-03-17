package br.com.pixgatelayeradapter.services;

import org.springframework.messaging.handler.annotation.Header;

import java.util.UUID;

public interface OutboxConsumerService {
    void consume(@Header UUID transactionId) throws Exception;
}
