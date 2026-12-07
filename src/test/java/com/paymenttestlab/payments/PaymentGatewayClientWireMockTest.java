package com.paymenttestlab.payments;

import java.math.BigDecimal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class PaymentGatewayClientWireMockTest {
    private static final String AUTHORIZATION_PATH = "/payments/authorize";
    private static final String CONTENT_TYPE = MediaType.APPLICATION_JSON_VALUE;

    @Autowired
    private RestClient.Builder restClientBuilder;

    @Autowired
    private ObjectMapper objectMapper;

    private WireMockServer wireMockServer;

    @BeforeEach
    void iniciaWireMockEnPuertoDinamico() {
        wireMockServer = new WireMockServer(options().dynamicPort());
        wireMockServer.start();
    }

    @AfterEach
    void detieneWireMock() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    void enviaLaSolicitudYDevuelveLaAutorizacionAprobada() {
        wireMockServer.stubFor(post(urlPathEqualTo(AUTHORIZATION_PATH))
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(CONTENT_TYPE))
                .withRequestBody(equalToJson("""
                        {
                          "transactionId": "TX-001",
                          "amount": 120.00,
                          "currency": "USD"
                        }
                        """))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE)
                        .withBody("""
                                {"authorizationId":"AUTH-001","status":"APPROVED"}
                                """)));

        PaymentAuthorizationResponse response = client().authorize(request("TX-001"));

        assertEquals("AUTH-001", response.authorizationId());
        assertEquals("APPROVED", response.status());
        wireMockServer.verify(1, postRequestedFor(urlPathEqualTo(AUTHORIZATION_PATH))
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(CONTENT_TYPE))
                .withRequestBody(equalToJson("""
                        {
                          "transactionId": "TX-001",
                          "amount": 120.00,
                          "currency": "USD"
                        }
                        """)));
    }

    @Test
    void enviaLaSolicitudYConservaLosDatosDelRechazo() {
        wireMockServer.stubFor(post(urlPathEqualTo(AUTHORIZATION_PATH))
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(CONTENT_TYPE))
                .withRequestBody(equalToJson("""
                        {
                          "transactionId": "TX-002",
                          "amount": 120.00,
                          "currency": "USD"
                        }
                        """))
                .willReturn(aResponse()
                        .withStatus(422)
                        .withHeader(HttpHeaders.CONTENT_TYPE, CONTENT_TYPE)
                        .withBody("""
                                {"code":"PAYMENT_DECLINED","message":"Pago rechazado"}
                                """)));

        PaymentDeclinedException exception = assertThrows(
                PaymentDeclinedException.class,
                () -> client().authorize(request("TX-002")));

        assertEquals("PAYMENT_DECLINED", exception.getCode());
        assertEquals("Pago rechazado", exception.getMessage());
        wireMockServer.verify(1, postRequestedFor(urlPathEqualTo(AUTHORIZATION_PATH))
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(CONTENT_TYPE))
                .withRequestBody(equalToJson("""
                        {
                          "transactionId": "TX-002",
                          "amount": 120.00,
                          "currency": "USD"
                        }
                        """)));
    }

    private PaymentGatewayClient client() {
        return new PaymentGatewayClient(restClientBuilder, objectMapper, wireMockServer.baseUrl());
    }

    private PaymentAuthorizationRequest request(String transactionId) {
        return new PaymentAuthorizationRequest(transactionId, new BigDecimal("120.00"), "USD");
    }
}
