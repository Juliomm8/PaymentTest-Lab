package com.paymenttestlab.payments;

import java.math.BigDecimal;
import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(PactConsumerTestExt.class)
@SpringBootTest
class PaymentGatewayClientPactTest {
    private static final String PROVIDER_NAME = "PaymentGatewayProvider";
    private static final String CONTENT_TYPE = MediaType.APPLICATION_JSON_VALUE;

    @Autowired
    private RestClient.Builder restClientBuilder;

    @Autowired
    private ObjectMapper objectMapper;

    @Pact(consumer = "PaymentTestLab", provider = PROVIDER_NAME)
    public RequestResponsePact authorizationInteractions(PactDslWithProvider builder) {
        return builder
                .given("la transacción TX-001 puede autorizarse")
                .uponReceiving("una solicitud de autorización aprobada")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE))
                .body(new PactDslJsonBody()
                        .stringValue("transactionId", "TX-001")
                        .decimalType("amount", new BigDecimal("120.00"))
                        .stringValue("currency", "USD"))
                .willRespondWith()
                .status(200)
                .headers(Map.of(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE))
                .body(new PactDslJsonBody()
                        .stringValue("authorizationId", "AUTH-001")
                        .stringValue("status", "APPROVED"))
                .given("la transacción TX-002 debe rechazarse")
                .uponReceiving("una solicitud de autorización rechazada")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE))
                .body(new PactDslJsonBody()
                        .stringValue("transactionId", "TX-002")
                        .decimalType("amount", new BigDecimal("120.00"))
                        .stringValue("currency", "USD"))
                .willRespondWith()
                .status(422)
                .headers(Map.of(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE))
                .body(new PactDslJsonBody()
                        .stringValue("code", "PAYMENT_DECLINED")
                        .stringValue("message", "Pago rechazado"))
                .toPact();
    }

    @Test
    @PactTestFor(
            providerName = PROVIDER_NAME,
            pactMethod = "authorizationInteractions",
            pactVersion = PactSpecVersion.V3)
    void consumeElContratoDeAprobacionYRechazo(MockServer mockServer) {
        PaymentGatewayClient client = new PaymentGatewayClient(
                restClientBuilder, objectMapper, mockServer.getUrl());

        PaymentAuthorizationResponse approved = client.authorize(request("TX-001"));

        assertEquals("AUTH-001", approved.authorizationId());
        assertEquals("APPROVED", approved.status());

        PaymentDeclinedException declined = assertThrows(
                PaymentDeclinedException.class,
                () -> client.authorize(request("TX-002")));
        assertEquals("PAYMENT_DECLINED", declined.getCode());
        assertEquals("Pago rechazado", declined.getMessage());
    }

    private PaymentAuthorizationRequest request(String transactionId) {
        return new PaymentAuthorizationRequest(transactionId, new BigDecimal("120.00"), "USD");
    }
}
