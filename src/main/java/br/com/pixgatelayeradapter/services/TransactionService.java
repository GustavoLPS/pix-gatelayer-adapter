package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.Transaction;

import java.util.Optional;
import java.util.UUID;

public interface TransactionService {
    Transaction save(Transaction transaction);
    Transaction markTransactionProcessing(UUID transactionId);
    void finishProcessing(UUID transactionId, String status);
    Optional<Transaction> findById(UUID transactionId);
    Optional<Transaction> findByIdOrIdempotencyKey(UUID transactionId, UUID idempotencyKey);
}
