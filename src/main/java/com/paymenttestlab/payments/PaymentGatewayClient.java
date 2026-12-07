package com.paymenttestlab.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentGatewayClient {
    private static final String AUTHORIZATION_PATH = "/payments/authorize";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PaymentGatewayClient(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${payment.gateway.base-url}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    public PaymentAuthorizationResponse authorize(PaymentAuthorizationRequest request) {
        return restClient.post()
                .uri(AUTHORIZATION_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .onStatus(status -> status.value() == 422, (clientRequest, clientResponse) -> {
                    PaymentDeclinedResponse declined = objectMapper.readValue(
                            clientResponse.getBody(), PaymentDeclinedResponse.class);
                    throw new PaymentDeclinedException(declined.code(), declined.message());
                })
                .body(PaymentAuthorizationResponse.class);
    }
}
