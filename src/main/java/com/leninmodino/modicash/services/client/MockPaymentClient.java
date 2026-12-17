package com.leninmodino.modicash.services.client;

import com.leninmodino.modicash.domain.PaymentError;
import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.validation.PaymentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Stands in for an external payment processor: validates the request,
 * then either fails it with an error code or approves it with a transaction ID.
 */
@Component
public class MockPaymentClient {

    /** Sending this as the payment reference simulates a processor failure (ERR006). */
    public static final String SIMULATED_FAILURE_REFERENCE = "Trigger ERR006";

    private static final Logger log = LoggerFactory.getLogger(MockPaymentClient.class);

    private final PaymentValidator validator;

    public MockPaymentClient(PaymentValidator validator) {
        this.validator = validator;
    }

    public PaymentResponseDTO sendPayment(PaymentRequestDTO request) {
        String clientRef = request.clientReference();
        log.info("Processing payment: clientReference={}, sender={}, receiver={}, amount={} {}",
                clientRef, mask(request.senderAccountNumber()), mask(request.receiverAccountNumber()),
                request.amount(), request.currency());

        Optional<PaymentError> error = validator.validate(request);
        if (error.isPresent()) {
            log.warn("Payment rejected: {} ({}), clientReference={}",
                    error.get(), error.get().message(), clientRef);
            return PaymentResponseDTO.failure(error.get(), clientRef);
        }

        if (SIMULATED_FAILURE_REFERENCE.equals(request.reference())) {
            log.error("Payment failed: simulated processor error, clientReference={}", clientRef);
            return PaymentResponseDTO.failure(PaymentError.ERR006, clientRef);
        }

        String transactionId = newTransactionId();
        log.info("Payment successful: transactionId={}, clientReference={}", transactionId, clientRef);
        return PaymentResponseDTO.success(transactionId, clientRef);
    }

    private static String newTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
    }

    /** Keeps account numbers out of the logs: only the last four digits are shown. */
    static String mask(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= 4) {
            return "****";
        }
        return "*".repeat(accountNumber.length() - 4) + accountNumber.substring(accountNumber.length() - 4);
    }
}
