package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.services.OutboxEventService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OutboxEventServiceImpl implements OutboxEventService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxEventServiceImpl(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Override
    @Transactional
    public List<OutboxEvent> findTop100PublishedFalse() {
        return outboxEventRepository.findTop100PublishedFalse();
    }

    @Override
    public Optional<OutboxEvent> findByTransactionId(UUID transactionId) {
        return outboxEventRepository.findByTransactionId(transactionId);
    }

    @Override
    public Integer updateEventType(OutboxEvent outboxEvent) {
        return outboxEventRepository.updateEventType(outboxEvent);
    }
}
