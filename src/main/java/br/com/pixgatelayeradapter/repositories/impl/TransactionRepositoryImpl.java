package br.com.pixgatelayeradapter.repositories.impl;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.TransactionRepository;
import static com.gustavo.generated.jooq.Tables.TRANSACTIONS;

import com.gustavo.generated.jooq.enums.Status;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TransactionRepositoryImpl implements TransactionRepository {
    private final DSLContext dsl;

    public TransactionRepositoryImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return dsl.select(
                TRANSACTIONS.ID,
                TRANSACTIONS.CORRELATION_ID,
                TRANSACTIONS.IDEMPOTENCY_KEY,
                TRANSACTIONS.STATUS,
                TRANSACTIONS.AMOUNT,
                TRANSACTIONS.RECIPIENTPIXKEY,
                TRANSACTIONS.DESCRIPTION,
                TRANSACTIONS.SENDERDOCUMENT,
                TRANSACTIONS.ERRORMESSAGE,
                TRANSACTIONS.CREATED_AT,
                TRANSACTIONS.UPDATED_AT
            )
            .from(TRANSACTIONS)
            .where(TRANSACTIONS.ID.eq(id))
            .fetchOptionalInto(Transaction.class);
    }

    @Override
    public Optional<Transaction> findByIdOrIdempotencyKey(UUID id, UUID idempotencyKey) {
        return dsl.select(
                        TRANSACTIONS.ID,
                        TRANSACTIONS.CORRELATION_ID,
                        TRANSACTIONS.STATUS,
                        TRANSACTIONS.AMOUNT,
                        TRANSACTIONS.RECIPIENTPIXKEY,
                        TRANSACTIONS.DESCRIPTION,
                        TRANSACTIONS.SENDERDOCUMENT,
                        TRANSACTIONS.ERRORMESSAGE,
                        TRANSACTIONS.CREATED_AT,
                        TRANSACTIONS.UPDATED_AT
                )
                .from(TRANSACTIONS)
                .where(TRANSACTIONS.IDEMPOTENCY_KEY.eq(idempotencyKey))
                .or(TRANSACTIONS.ID.eq(id))
                .fetchOptionalInto(Transaction.class);
    }

    @Override
    public Transaction save(Transaction transaction) {
        return dsl.insertInto(TRANSACTIONS)
                .set(TRANSACTIONS.ID, transaction.getId())
                .set(TRANSACTIONS.CORRELATION_ID, transaction.getCorrelationId())
                .set(TRANSACTIONS.STATUS, Status.valueOf(transaction.getStatus().name()))
                .set(TRANSACTIONS.IDEMPOTENCY_KEY, transaction.getIdemPotencyKey())
                .set(TRANSACTIONS.AMOUNT, transaction.getAmount())
                .set(TRANSACTIONS.RECIPIENTPIXKEY, transaction.getRecipientPixKey())
                .set(TRANSACTIONS.DESCRIPTION, transaction.getDescription())
                .set(TRANSACTIONS.SENDERDOCUMENT, transaction.getSenderDocument())
                .set(TRANSACTIONS.UPDATED_AT, LocalDateTime.now())
                .returning()
                .fetchOne()
                .into(Transaction.class);
    }

    @Override
    public Integer updateStatus(Transaction transaction) {
        return dsl.update(TRANSACTIONS)
            .set(TRANSACTIONS.STATUS, Status.valueOf(transaction.getStatus().name()))
            .set(TRANSACTIONS.UPDATED_AT, LocalDateTime.now())
            .where(TRANSACTIONS.ID.eq(transaction.getId()))
            .execute();
    }


}
