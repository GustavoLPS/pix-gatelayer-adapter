package br.com.pixgatelayeradapter.repositories.impl;

import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import com.gustavo.generated.jooq.enums.EventTypeEnum;
import com.jayway.jsonpath.JsonPath;
import org.jooq.DSLContext;
import org.jooq.JSONB;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gustavo.generated.jooq.Tables.OUTBOX_EVENTS;

@Repository
public class OutboxEventRepositoryImpl implements OutboxEventRepository {

    private final DSLContext dsl;

    public OutboxEventRepositoryImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public OutboxEvent findById(UUID id) {
        return dsl.select(OUTBOX_EVENTS)
                .from(OUTBOX_EVENTS)
                .where(OUTBOX_EVENTS.ID.eq(id))
                .fetchOneInto(OutboxEvent.class);
    }

    @Override
    public OutboxEvent save(OutboxEvent outboxEvent) {
        return dsl.insertInto(OUTBOX_EVENTS)
            .set(OUTBOX_EVENTS.ID, outboxEvent.getId())
            .set(OUTBOX_EVENTS.TRANSACTION_ID, outboxEvent.getTransactionId())
            .set(OUTBOX_EVENTS.EVENT_TYPE, EventTypeEnum.valueOf(outboxEvent.getEventType().name()))
            .set(OUTBOX_EVENTS.PAYLOAD, JSONB.valueOf(outboxEvent.getPayload()))
            .set(OUTBOX_EVENTS.UPDATED_AT, LocalDateTime.now())
            .returning()
            .fetchOne()
            .into(OutboxEvent.class);
    }

    @Override
    public List<OutboxEvent> findTop100PublishedFalse() {
        return dsl.select(OUTBOX_EVENTS)
            .from(OUTBOX_EVENTS)
            .where(OUTBOX_EVENTS.PUBLISHED.eq(false))
            .orderBy(OUTBOX_EVENTS.CREATED_AT.asc())
            .limit(100)
            .forUpdate()
            .skipLocked()
            .fetchInto(OutboxEvent.class);
    }

    @Override
    public Optional<OutboxEvent> findByTransactionId(UUID transactionId) {
        return dsl.select(OUTBOX_EVENTS)
                .from(OUTBOX_EVENTS)
                .where(OUTBOX_EVENTS.TRANSACTION_ID.eq(transactionId))
                .fetchOptionalInto(OutboxEvent.class);
    }

    @Override
    public Integer updateEventType(OutboxEvent outboxEvent) {
        return dsl.update(OUTBOX_EVENTS)
            .set(OUTBOX_EVENTS.EVENT_TYPE, EventTypeEnum.valueOf(outboxEvent.getEventType().name()))
            .set(OUTBOX_EVENTS.UPDATED_AT, LocalDateTime.now())
            .where(OUTBOX_EVENTS.ID.eq(outboxEvent.getId()))
            .execute();
    }

    @Override
    public Integer markPublished(UUID eventId) {
        return dsl.update(OUTBOX_EVENTS)
                .set(OUTBOX_EVENTS.PUBLISHED, true)
                .set(OUTBOX_EVENTS.UPDATED_AT, LocalDateTime.now())
                .where(OUTBOX_EVENTS.ID.eq(eventId))
                .execute();
    }

    @Override
    public Integer updatePublished(OutboxEvent outboxEvent) {
        return dsl.update(OUTBOX_EVENTS)
            .set(OUTBOX_EVENTS.PUBLISHED, true)
            .set(OUTBOX_EVENTS.UPDATED_AT, LocalDateTime.now())
            .where(OUTBOX_EVENTS.ID.eq(outboxEvent.getId()))
            .execute();
    }
}
