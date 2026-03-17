package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.exceptions.IdempotencyLockException;
import br.com.pixgatelayeradapter.exceptions.TransactionNotFoundException;
import br.com.pixgatelayeradapter.exceptions.TransferInterruptedException;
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
        UUID correlationIdHeader = correlationId != null
                ? correlationId
                : UUID.randomUUID();

        MDC.put("correlationId", correlationIdHeader.toString());

        logger.info("Starting transfer");

        UUID transactionId = UUID.randomUUID();

        String lockKey = "lock:idempotencyKey:" + pixTransferRequest.idempotencyKey();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean isLocked = lock.tryLock(5, 15, TimeUnit.SECONDS);

            if (!isLocked) {
                throw new IdempotencyLockException();
            }

            return processTransfer(pixTransferRequest, correlationIdHeader, transactionId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Transfer interrupted", e);
            throw new TransferInterruptedException();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            MDC.clear();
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

        logger.info("Transaction created: {}", transactionId);

        return transactionSaved;
    }

    @Override
    public Transaction getTransactionStatus(UUID transactionId) throws Exception {
        return transactionRepository.findById(transactionId)
            .orElseThrow(() -> {
                logger.error("Transaction not found: {}", transactionId);
                return new TransactionNotFoundException(transactionId);
            });
    }
}
