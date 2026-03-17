package br.com.pixgatelayeradapter.requests;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.models.Transaction;

import java.time.LocalDateTime;
import java.util.UUID;

public record PixTransferResponse(
        UUID id,
        TransactionStatusEnum status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PixTransferResponse from(Transaction transaction) {
        return new PixTransferResponse(
            transaction.getId(),
            transaction.getStatus(),
            transaction.getCreatedAt(),
            transaction.getUpdatedAt()
        );
    }
}
