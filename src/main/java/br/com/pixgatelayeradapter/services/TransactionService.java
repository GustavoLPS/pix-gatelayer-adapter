package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.Transaction;

import java.util.UUID;

public interface TransactionService {
    Transaction markTransactionProcessing(UUID transactionId);
    void finishProcessing(UUID transactionId, String status);
}
