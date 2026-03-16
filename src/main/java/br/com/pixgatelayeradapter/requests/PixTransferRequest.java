package br.com.pixgatelayeradapter.requests;

import br.com.pixgatelayeradapter.validations.ValidCpfCnpj;
import br.com.pixgatelayeradapter.validations.ValidPixKey;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record PixTransferRequest(
        @NotBlank(message = "O campo chave de idempotência não pode ser nulo")
        UUID idempotencyKey,

        @NotNull(message = "O campo de valor não pode ser nulo")
        @Positive(message = "O campo valor deve ser positivo")
        BigDecimal amount,

        @NotBlank(message = "O campo chave pix não pode ser nulo")
        @ValidPixKey(message = "Chave pix inválida")
        String recipientPixKey,

        @Min(value = 3, message = "O campo descrição deve conter ao menos 3 caracteres")
        String description,

        @NotBlank(message = "O campo documento do remetente não pode ser nulo")
        @ValidCpfCnpj(message = "Cpf ou Cnpj inválido")
        String senderDocument
) { }
