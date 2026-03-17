package br.com.pixgatelayeradapter.services;

import java.util.UUID;

public interface OutboxProcessorService {
    void process(UUID transactionId) throws Exception;
}
