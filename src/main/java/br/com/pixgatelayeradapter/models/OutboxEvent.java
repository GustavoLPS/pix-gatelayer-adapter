package br.com.pixgatelayeradapter.models;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OutboxEvent {
    private UUID id;
    private UUID transactionId;
    private EventTypeEnum eventType;
    private String payload;
    private Boolean published;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
