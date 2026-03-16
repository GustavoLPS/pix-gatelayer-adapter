package br.com.pixgatelayeradapter.services;

public interface OutboxConsumerService {
    void consume(String payload) throws Exception;
}
