package br.com.pixgatelayeradapter.services;

import br.com.pixgatelayeradapter.services.impl.BankSoapClientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BankSoapClientServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private BankSoapClientServiceImpl service;

    @Test
    void shouldCallBankSoapService() {
        // given
        String response =
                "<transferResponse><status>SUCCESS</status></transferResponse>";

        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(String.class)
        )).thenReturn(response);

        // when
        String result = service.transfer("123");

        // then
        assertTrue(result.contains("SUCCESS"));

        verify(restTemplate).postForObject(
                eq("http://localhost:8089/bank/transfer"),
                any(),
                eq(String.class)
        );
    }

    @Test
    void shouldSendXmlContentType() {
        // given
        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(String.class)
        )).thenReturn("<ok/>");

        // when
        service.transfer("123");

        // then
        verify(restTemplate).postForObject(
                anyString(),
                argThat(request -> {
                    HttpEntity<?> entity = (HttpEntity<?>) request;
                    return entity.getHeaders().getContentType()
                            .equals(MediaType.TEXT_XML);
                }),
                eq(String.class)
        );
    }

    @Test
    void shouldContainTransactionIdInSoapBody() {
        // given
        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(String.class)
        )).thenReturn("<ok/>");

        // when
        service.transfer("abc-123");

        // then
        verify(restTemplate).postForObject(
                anyString(),
                argThat(request -> {
                    HttpEntity<?> entity = (HttpEntity<?>) request;
                    String body = (String) entity.getBody();
                    return body.contains("<transactionId>abc-123</transactionId>");
                }),
                eq(String.class)
        );
    }
}
