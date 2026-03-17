package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.repositories.TransactionRepository;
import br.com.pixgatelayeradapter.services.OutboxEventService;
import br.com.pixgatelayeradapter.services.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionServiceImpl implements TransactionService {
    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final OutboxEventService outboxEventService;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            OutboxEventService outboxEventService
    ) {
        this.transactionRepository = transactionRepository;
        this.outboxEventService = outboxEventService;
    }

    @Override
    public Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public Transaction markTransactionProcessing(UUID transactionId) {
        Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);

        if (optionalTransaction.isEmpty()) {
            logger.error("Transaction {} not found", transactionId);
            return null;
        }

        Transaction transaction = optionalTransaction.get();

        if (!TransactionStatusEnum.PENDING.equals(transaction.getStatus())) {
            logger.info(
                    "Transaction {} already processed status={}",
                    transactionId,
                    transaction.getStatus()
            );

            return null;
        }

        MDC.put("correlationId",
                transaction.getCorrelationId().toString());

        transaction.setStatus(TransactionStatusEnum.PROCESSING);

        transactionRepository.updateStatus(transaction);

        Optional<OutboxEvent> event =
                outboxEventService.findByTransactionId(transactionId);
        if (event.isEmpty()) {
            logger.error("Outbox Event not found for transaction {}", transactionId);
            throw new IllegalStateException("Outbox event not found");
        }
        event.get().setEventType(EventTypeEnum.PROCESSING);

        outboxEventService.updateEventType(event.get());

        logger.info("Transaction {} marked as PROCESSING", transactionId);

        return transaction;
    }

    @Override
    @Transactional
    public void finishProcessing(UUID transactionId, String status) {
        Transaction transaction =
                transactionRepository.findById(transactionId)
                        .orElseThrow();

        Optional<OutboxEvent> event =
                outboxEventService.findByTransactionId(transactionId);
        if (event.isEmpty()) {
            logger.error("Outbox Event not found for transaction {}", transactionId);
            throw new IllegalStateException("Outbox event not found");
        }

        if ("SUCCESS".equals(status)) {

            transaction.setStatus(TransactionStatusEnum.SUCCESS);
            event.get().setEventType(EventTypeEnum.SUCCESS);

            logger.info("Transaction {} SUCCESS", transactionId);

        } else {

            transaction.setStatus(TransactionStatusEnum.FAIL);
            event.get().setEventType(EventTypeEnum.FAIL);

            logger.error("Transaction {} FAIL", transactionId);
        }

        transactionRepository.updateStatus(transaction);
        outboxEventService.updateEventType(event.get());

        MDC.clear();
    }

    @Override
    public Optional<Transaction> findById(UUID transactionId) {
        return transactionRepository.findById(transactionId);
    }

    @Override
    public Optional<Transaction> findByIdOrIdempotencyKey(UUID transactionId, UUID idempotencyKey) {
        return transactionRepository.findByIdOrIdempotencyKey(transactionId, idempotencyKey);
    }
}
