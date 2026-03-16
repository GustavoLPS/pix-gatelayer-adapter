package br.com.pixgatelayeradapter.repositories;

import br.com.pixgatelayeradapter.models.Transaction;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {
    Optional<Transaction> findById(UUID id);
    Optional<Transaction> findByIdOrIdempotencyKey(UUID id, UUID idempotencyKey);
    Transaction save(Transaction transaction);
    Integer updateStatus(Transaction transaction);
}
