package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.requests.PixTransferRequest;

import java.util.UUID;

public interface PixTransferService {
    Transaction initiateTransfer(PixTransferRequest pixTransferRequest, UUID correlationId);
    Transaction getTransactionStatus(UUID transactionId) throws Exception;
}
