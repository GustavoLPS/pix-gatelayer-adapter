package br.com.pixgatelayeradapter.controllers;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.requests.PixTransferRequest;
import br.com.pixgatelayeradapter.requests.PixTransferResponse;
import br.com.pixgatelayeradapter.services.PixTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/pix")
@Tag(name = "Transferências", description = "Operações de pix")
public class PixTransferController {

    private final PixTransferService pixTransferService;

    public PixTransferController(PixTransferService pixTransferService) {
        this.pixTransferService = pixTransferService;
    }

    @PostMapping("/transferencias")
    @Operation(summary = "Solicitar uma transferência")
    public ResponseEntity<PixTransferResponse> initiateTransfer(
        @Valid @RequestBody PixTransferRequest pixTransferRequest,
        @RequestHeader(value = "X-Correlation-Id", required = false) UUID correlationId) {
        Transaction transaction = pixTransferService.initiateTransfer(pixTransferRequest, correlationId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(PixTransferResponse.from(transaction));
    }

    @GetMapping("/transferencias/{transactionId}")
    @Operation(summary = "Solicitar status de uma transferência")
    public ResponseEntity<PixTransferResponse> getTransferStatus(@PathVariable UUID transactionId) throws Exception {
        Transaction transaction = pixTransferService.getTransactionStatus(transactionId);
        return ResponseEntity.ok()
                .header("X-Correlation-Id", transaction.getCorrelationId().toString())
                .body(PixTransferResponse.from(transaction));
    }
}
