package com.leninmodino.modicash.services.client;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.validation.PaymentValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MockPaymentClientTest {

    private final MockPaymentClient client = new MockPaymentClient(new PaymentValidator());

    private static PaymentRequestDTO request(String reference) {
        return new PaymentRequestDTO("REF-1", "1234567890", "0987654321", new BigDecimal("250"), "NAD", reference);
    }

    @Test
    void approvesAValidPaymentWithAUniqueTransactionId() {
        PaymentResponseDTO first = client.sendPayment(request("Lunch"));
        PaymentResponseDTO second = client.sendPayment(request("Lunch"));

        assertThat(first.status()).isEqualTo("SUCCESS");
        assertThat(first.errorCode()).isNull();
        assertThat(first.clientReference()).isEqualTo("REF-1");
        assertThat(first.transactionId()).matches("TXN-[0-9A-F]{12}");
        assertThat(second.transactionId()).isNotEqualTo(first.transactionId());
    }

    @Test
    void simulatesAProcessorFailure() {
        PaymentResponseDTO response = client.sendPayment(request(MockPaymentClient.SIMULATED_FAILURE_REFERENCE));

        assertThat(response.status()).isEqualTo("FAILED");
        assertThat(response.errorCode()).isEqualTo("ERR006");
        assertThat(response.transactionId()).isNull();
    }

    @Test
    void reportsValidationErrorsWithTheirMessage() {
        PaymentRequestDTO overLimit = new PaymentRequestDTO("REF-1", "1234567890", "0987654321", new BigDecimal("2000"), "NAD", "Rent");

        PaymentResponseDTO response = client.sendPayment(overLimit);

        assertThat(response.errorCode()).isEqualTo("ERR005");
        assertThat(response.message()).isEqualTo("Amount exceeds transaction limit");
    }

    @Test
    void masksAccountNumbersForLogging() {
        assertThat(MockPaymentClient.mask("1234567890")).isEqualTo("******7890");
        assertThat(MockPaymentClient.mask("123")).isEqualTo("****");
        assertThat(MockPaymentClient.mask(null)).isEqualTo("****");
    }
}
