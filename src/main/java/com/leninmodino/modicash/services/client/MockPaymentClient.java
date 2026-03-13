package com.leninmodino.modicash.services.client;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MockPaymentClient {

    /**
     * Simulates sending a P2P payment request.
     * Handles validation errors (ERR001–ERR005) and internal errors (ERR006),
     * returning a structured PaymentResponseDTO.
     *
     * @param request The payment request details
     * @return PaymentResponseDTO with status, error code, transaction ID, client reference, and message
     */
    public PaymentResponseDTO sendPayment(PaymentRequestDTO request) {
        String clientRef = request.clientReference();

        // Log incoming request
        log.info("Processing payment request: clientReference={}, sender={}, receiver={}, amount={}, currency={}, reference={}",
                clientRef, request.senderAccountNumber(), request.receiverAccountNumber(), request.amount(), request.currency(), request.reference());

        // -------------------------
        // ERR001: Missing required fields
        // -------------------------
        if (request.clientReference() == null || request.clientReference().isBlank() ||
                request.senderAccountNumber() == null || request.senderAccountNumber().isBlank() ||
                request.receiverAccountNumber() == null || request.receiverAccountNumber().isBlank() ||
                request.currency() == null || request.currency().isBlank() ||
                request.reference() == null || request.reference().isBlank()) {
            log.warn("Payment failed: Missing required field, clientReference={}", clientRef);
            return new PaymentResponseDTO("FAILED", "ERR001", null, clientRef, "Missing required field");
        }

        // -------------------------
        // ERR002: Invalid account numbers
        // -------------------------
        if (!request.senderAccountNumber().matches("\\d{10,}")) {
            log.warn("Payment failed: Invalid sender account number format, clientReference={}", clientRef);
            return new PaymentResponseDTO("FAILED", "ERR002", null, clientRef, "Invalid sender account number format");
        }
        if (!request.receiverAccountNumber().matches("\\d{10,}")) {
            log.warn("Payment failed: Invalid receiver account number format, clientReference={}", clientRef);
            return new PaymentResponseDTO("FAILED", "ERR002", null, clientRef, "Invalid receiver account number format");
        }

        // -------------------------
        // ERR003: Invalid currency
        // -------------------------
        if (!"NAD".equals(request.currency())) {
            log.warn("Payment failed: Invalid currency {}, clientReference={}", request.currency(), clientRef);
            return new PaymentResponseDTO("FAILED", "ERR003", null, clientRef, "Invalid currency");
        }

        // -------------------------
        // ERR004: Invalid amount
        // -------------------------
        if (request.amount() <= 0) {
            log.warn("Payment failed: Invalid amount {}, clientReference={}", request.amount(), clientRef);
            return new PaymentResponseDTO("FAILED", "ERR004", null, clientRef, "Invalid amount");
        }

        // -------------------------
        // ERR005: Amount exceeds limit
        // -------------------------
        if (request.amount() > 1000) {
            log.warn("Payment failed: Amount exceeds limit, amount={}, clientReference={}", request.amount(), clientRef);
            return new PaymentResponseDTO("FAILED", "ERR005", null, clientRef, "Insufficient funds");
        }

        // -------------------------
        // ERR006: Simulated internal error
        // -------------------------
        if ("Trigger ERR006".equals(request.reference())) {
            log.error("Payment failed: Triggered ERR006 for internal processing error, clientReference={}", clientRef);
            return new PaymentResponseDTO("FAILED", "ERR006", null, clientRef, "Internal processing error");
        }

        // -------------------------
        // SUCCESS: Generate transaction
        // -------------------------
        try {
            String txnId = "TXN" + System.currentTimeMillis();

            log.info("Payment successful: transactionId={}, clientReference={}", txnId, clientRef);

            return new PaymentResponseDTO(
                    "SUCCESS",
                    null,
                    txnId,
                    clientRef,
                    "Payment processed successfully"
            );
        } catch (Exception e) {
            log.error("Payment failed: Internal processing exception, clientReference={}, error={}", clientRef, e.getMessage(), e);
            return new PaymentResponseDTO("FAILED", "ERR006", null, clientRef, "Internal processing error");
        }
    }
}