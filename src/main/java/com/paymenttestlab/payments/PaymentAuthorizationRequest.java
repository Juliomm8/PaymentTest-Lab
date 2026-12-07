package com.paymenttestlab.payments;

import java.math.BigDecimal;

public record PaymentAuthorizationRequest(String transactionId, BigDecimal amount, String currency) {
}
