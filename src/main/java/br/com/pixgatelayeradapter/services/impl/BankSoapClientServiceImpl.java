package br.com.pixgatelayeradapter.services.impl;

import br.com.pixgatelayeradapter.services.BankSoapClientService;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BankSoapClientServiceImpl implements BankSoapClientService {

    private final RestTemplate restTemplate;

    public BankSoapClientServiceImpl(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @Override
    public String transfer(String transactionId) {
        String soapRequest = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
               <soapenv:Body>
                  <transferRequest>
                     <transactionId>%s</transactionId>
                  </transferRequest>
               </soapenv:Body>
            </soapenv:Envelope>""".formatted(transactionId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);

        HttpEntity<String> request = new HttpEntity<>(soapRequest, headers);

        return restTemplate.postForObject(
        "http://localhost:8089/bank/transfer",
            request,
            String.class
        );
    }
}
