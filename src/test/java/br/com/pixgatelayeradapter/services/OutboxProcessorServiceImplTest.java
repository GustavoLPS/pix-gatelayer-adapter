package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.services.impl.OutboxProcessorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OutboxProcessorServiceImplTest {
    @Mock
    private TransactionService transactionService;

    @Mock
    private BankSoapClientService bankSoapClientService;

    @InjectMocks
    private OutboxProcessorServiceImpl service;

    @Test
    void shouldProcessTransactionSuccessfully() throws Exception {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        String xmlResponse =
                "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">\n" +
                "    <soap:Body>\n" +
                "        <transferResponse>\n" +
                "            <status>SUCCESS</status>\n" +
                "            <bankTransactionId>123456789</bankTransactionId>\n" +
                "        </transferResponse>\n" +
                "    </soap:Body>\n" +
                "</soap:Envelope>";

        when(transactionService.markTransactionProcessing(transactionId))
                .thenReturn(transaction);

        when(bankSoapClientService.transfer(any()))
                .thenReturn(xmlResponse);

        service.process(transactionId);

        verify(transactionService)
                .finishProcessing(transactionId, "SUCCESS");
    }

    @Test
    void shouldMarkTransactionFailWhenBankCallFails() throws Exception {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        when(transactionService.markTransactionProcessing(transactionId))
                .thenReturn(transaction);

        when(bankSoapClientService.transfer(any()))
                .thenThrow(new RuntimeException("bank error"));

        assertThrows(RuntimeException.class,
                () -> service.process(transactionId));

        verify(transactionService)
                .finishProcessing(transactionId, "FAIL");
    }

    @Test
    void shouldDoNothingWhenTransactionIsNull() throws Exception {
        UUID transactionId = UUID.randomUUID();

        when(transactionService.markTransactionProcessing(transactionId))
                .thenReturn(null);

        service.process(transactionId);

        verify(bankSoapClientService, never())
                .transfer(any());

        verify(transactionService, never())
                .finishProcessing(any(), any());
    }

    @Test
    void shouldFailWhenXmlIsInvalid() throws Exception {
        UUID transactionId = UUID.randomUUID();

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        when(transactionService.markTransactionProcessing(transactionId))
                .thenReturn(transaction);

        when(bankSoapClientService.transfer(any()))
                .thenReturn("invalid xml");

        assertThrows(RuntimeException.class,
                () -> service.process(transactionId));

        verify(transactionService)
                .finishProcessing(transactionId, "FAIL");
    }
}
