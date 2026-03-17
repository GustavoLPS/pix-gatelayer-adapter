package br.com.pixgatelayeradapter.controllers;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.requests.PixTransferRequest;
import br.com.pixgatelayeradapter.services.PixTransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PixTransferController.class)
public class PixTransferControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PixTransferService pixTransferService;

    @TestConfiguration
    static class Config {
        @Bean
        public PixTransferService pixTransferService() {
            return mock(PixTransferService.class);
        }
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldInitiateTransfer() throws Exception {
        UUID correlationId = UUID.randomUUID();

        PixTransferRequest request = generatePixTranferRequest();

        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCorrelationId(correlationId);

        when(pixTransferService.initiateTransfer(any(), eq(correlationId)))
                .thenReturn(transaction);

        mockMvc.perform(post("/v1/pix/transferencias")
                        .header("X-Correlation-Id", correlationId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        verify(pixTransferService)
                .initiateTransfer(any(), eq(correlationId));
    }

    @Test
    void shouldInitiateTransferWithoutCorrelationId() throws Exception {
        PixTransferRequest request = generatePixTranferRequest();

        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCorrelationId(UUID.randomUUID());

        when(pixTransferService.initiateTransfer(any(), isNull()))
                .thenReturn(transaction);

        mockMvc.perform(post("/v1/pix/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        verify(pixTransferService)
                .initiateTransfer(any(), isNull());
    }

    @Test
    void shouldGetTransferStatus() throws Exception {
        UUID transactionId = UUID.randomUUID();
        UUID correlationId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setCorrelationId(correlationId);

        when(pixTransferService.getTransactionStatus(transactionId))
                .thenReturn(transaction);

        mockMvc.perform(get("/v1/pix/transferencias/{id}", transactionId))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "X-Correlation-Id",
                        correlationId.toString()
                ));

        verify(pixTransferService)
                .getTransactionStatus(transactionId);
    }

    private PixTransferRequest generatePixTranferRequest() {
        return new PixTransferRequest(
            UUID.randomUUID(),
            new BigDecimal("100.00"),
            "646.996.640-32",
            "Pagamento de teste",
            "260.436.400-07"
        );
    }
}
