package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.services.BankSoapClientService;
import br.com.pixgatelayeradapter.services.OutboxProcessorService;
import br.com.pixgatelayeradapter.services.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
public class OutboxProcessorServiceImpl implements OutboxProcessorService {
    private static final Logger logger = LoggerFactory.getLogger(OutboxProcessorServiceImpl.class);

    private final TransactionService transactionService;
    private final BankSoapClientService bankSoapClientService;

    public OutboxProcessorServiceImpl(
            TransactionService transactionService,
            BankSoapClientService bankSoapClientService) {
        this.transactionService = transactionService;
        this.bankSoapClientService = bankSoapClientService;
    }

    @Override
    public void process(UUID transactionId) throws Exception {
        Transaction transaction = transactionService.markTransactionProcessing(transactionId);
        if (transaction == null) {
            return;
        }

        try {
            logger.info("Calling bank for transaction={}", transactionId);

            String response =
                    bankSoapClientService.transfer(transaction.toString());

            String status = extractStatus(response);

            transactionService.finishProcessing(transactionId, status);
        } catch (Exception e) {
            logger.error("Bank call failed transaction={}", transactionId, e);

            transactionService.finishProcessing(transactionId, "FAIL");

            throw new RuntimeException(e);
        }
    }

    private String extractStatus(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document doc = builder.parse(
                new ByteArrayInputStream(xml.getBytes())
        );

        XPath xpath = XPathFactory.newInstance().newXPath();

        return xpath.evaluate(
                "//transferResponse/status",
                doc
        );
    }
}
