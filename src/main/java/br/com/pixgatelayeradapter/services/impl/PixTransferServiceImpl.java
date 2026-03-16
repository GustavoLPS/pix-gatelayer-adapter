package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.repositories.TransactionRepository;
import br.com.pixgatelayeradapter.requests.PixTransferRequest;
import br.com.pixgatelayeradapter.services.PixTransferService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class PixTransferServiceImpl implements PixTransferService {
    private static final Logger logger = LoggerFactory.getLogger(PixTransferServiceImpl.class);

    private final RedissonClient redissonClient;
    private final TransactionRepository transactionRepository;
    private final OutboxEventRepository outboxEventRepository;

    public PixTransferServiceImpl(
            RedissonClient redissonClient,
            TransactionRepository transactionRepository,
            OutboxEventRepository outboxEventRepository
    ) {
        this.redissonClient = redissonClient;
        this.transactionRepository = transactionRepository;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Override
    @Transactional
    public Transaction initiateTransfer(PixTransferRequest pixTransferRequest, UUID correlationId) {
        UUID correlationIdHeader = correlationId != null && !correlationId.toString().isBlank()
                ? correlationId
                : UUID.randomUUID();
        MDC.put("correlationId", correlationIdHeader.toString());
        logger.info("Starting transfer");

        UUID transactionId = UUID.randomUUID();
        String lockKey = "lock:idempotencyKey: " + pixTransferRequest.idempotencyKey();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean isLocked = lock.tryLock(5, 15, TimeUnit.SECONDS);

            if (isLocked) {
                return processTransfer(pixTransferRequest, correlationIdHeader, transactionId);
            } else {
                throw new IllegalStateException("Conta temporariamente bloqueada");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Processamento interrompido");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional
    public Transaction processTransfer(PixTransferRequest pixTransferRequest, UUID correlationId, UUID transactionId) {
        Optional<Transaction> transaction =
                transactionRepository.findByIdOrIdempotencyKey(transactionId, pixTransferRequest.idempotencyKey());
        if (transaction.isPresent()) {
            logger.info("Transaction {} already exists, returning existing status: {}",
                    transaction.get().getId(), transaction.get().getStatus());
            return transaction.get();
        }

        Transaction newTransaction = new Transaction(
                transactionId,
                correlationId,
                pixTransferRequest.idempotencyKey(),
                TransactionStatusEnum.PENDING,
                pixTransferRequest.amount(),
                pixTransferRequest.recipientPixKey(),
                pixTransferRequest.description(),
                pixTransferRequest.senderDocument()
        );

        Transaction transactionSaved = transactionRepository.save(newTransaction);

        OutboxEvent event = new OutboxEvent();
        event.setId(UUID.randomUUID());
        event.setTransactionId(transactionSaved.getId());
        event.setEventType(EventTypeEnum.PENDING);
        event.setPayload("{\"transactionId\":\"" + transactionId.toString() +"\"}");

        outboxEventRepository.save(event);

        return transactionSaved;
    }

    @Override
    public Transaction getTransactionStatus(UUID transactionId) throws Exception {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);

        if (transaction.isEmpty()){
            logger.error("Not found transaction: {}", transactionId.toString());
            throw new Exception("Transaction não encontrada");
        }
        logger.info("Transaction founded: {}, Status: {}", transaction.get().getId(), transaction.get().getStatus());
        return transaction.get();
    }
}
