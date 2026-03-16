package br.com.pixgatelayeradapter.models;

import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {

    private UUID id;
    private UUID correlationId;
    private UUID idemPotencyKey;
    private TransactionStatusEnum status;
    private BigDecimal amount;
    private String recipientPixKey;
    private String description;
    private String senderDocument;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Transaction(
        UUID id,
        UUID correlationId,
        UUID idemPotencyKey,
        TransactionStatusEnum status,
        BigDecimal amount,
        String recipientPixKey,
        String description,
        String senderDocument) {
            this.id = id;
            this.correlationId = correlationId;
            this.idemPotencyKey = idemPotencyKey;
            this.status = status;
            this.amount = amount;
            this.recipientPixKey = recipientPixKey;
            this.description = description;
            this.senderDocument = senderDocument;
    }

    public Transaction(
            UUID id,
            UUID correlationId,
            UUID idemPotencyKey,
            TransactionStatusEnum status,
            BigDecimal amount,
            String recipientPixKey,
            String description,
            String senderDocument,
            String errorMessage) {
        this.id = id;
        this.correlationId = correlationId;
        this.idemPotencyKey = idemPotencyKey;
        this.status = status;
        this.amount = amount;
        this.recipientPixKey = recipientPixKey;
        this.description = description;
        this.senderDocument = senderDocument;
        this.errorMessage = errorMessage;
    }
}
