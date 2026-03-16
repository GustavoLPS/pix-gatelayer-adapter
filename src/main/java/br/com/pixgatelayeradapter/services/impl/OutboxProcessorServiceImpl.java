package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.enums.EventTypeEnum;
import br.com.pixgatelayeradapter.enums.TransactionStatusEnum;
import br.com.pixgatelayeradapter.models.OutboxEvent;
import br.com.pixgatelayeradapter.models.Transaction;
import br.com.pixgatelayeradapter.repositories.OutboxEventRepository;
import br.com.pixgatelayeradapter.repositories.TransactionRepository;
import br.com.pixgatelayeradapter.services.BankSoapClientService;
import br.com.pixgatelayeradapter.services.OutboxProcessorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.util.Optional;
import java.util.UUID;

@Service
public class OutboxProcessorServiceImpl implements OutboxProcessorService {
    private static final Logger logger = LoggerFactory.getLogger(OutboxProcessorServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final BankSoapClientService bankSoapClientService;

    public OutboxProcessorServiceImpl(
            TransactionRepository transactionRepository,
            OutboxEventRepository outboxEventRepository,
            BankSoapClientService bankSoapClientService) {
        this.transactionRepository = transactionRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.bankSoapClientService = bankSoapClientService;
    }

    @Override
    @Transactional
    public void process(UUID transactionId) throws Exception {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isEmpty()) {
            logger.error("Transação {} não encontrada", transactionId);
            return;
        }

        if (!TransactionStatusEnum.PENDING.equals(transaction.get().getStatus())) {
            logger.error("Transação já processada e com status: {}", transaction.get().getStatus());
            return;
        }
        MDC.put("correlationId", transaction.get().getCorrelationId().toString());
        logger.info("Processing transaction: {}", transaction.get().getId());

        transaction.get().setStatus(TransactionStatusEnum.PROCESSING);
        transactionRepository.updateStatus(transaction.get());

        OutboxEvent outboxEvent = outboxEventRepository.findByTransactionId(transaction.get().getId());
        outboxEvent.setEventType(EventTypeEnum.PROCESSING);
        outboxEventRepository.updateEventType(outboxEvent);

        logger.info("Calling bank");
        String response = bankSoapClientService.transfer(transaction.get().toString());
        String status = extractStatus(response);

        if ("SUCCESS".equals(status)) {
            transaction.get().setStatus(TransactionStatusEnum.SUCCESS);
            outboxEvent.setEventType(EventTypeEnum.SUCCESS);
            logger.info("Transação {} concluída com sucesso", transaction.get().getId());
        } else {
            transaction.get().setStatus(TransactionStatusEnum.FAIL);
            outboxEvent.setEventType(EventTypeEnum.FAIL);
            logger.error("Não foi possível concluir a transação com o banco");
        }
        transactionRepository.updateStatus(transaction.get());
        outboxEventRepository.updateEventType(outboxEvent);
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
