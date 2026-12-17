package com.leninmodino.modicash.dtos;

import com.leninmodino.modicash.domain.PaymentError;

public record PaymentResponseDTO(
        String status,
        String errorCode,
        String transactionId,
        String clientReference,
        String message
) {

    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    public static PaymentResponseDTO success(String transactionId, String clientReference) {
        return new PaymentResponseDTO(SUCCESS, null, transactionId, clientReference, "Payment processed successfully");
    }

    public static PaymentResponseDTO failure(PaymentError error, String clientReference) {
        return new PaymentResponseDTO(FAILED, error.name(), null, clientReference, error.message());
    }

    public boolean isSuccess() {
        return SUCCESS.equals(status);
    }

    /** The API response, which leaves out the client reference. */
    public PaymentResponseApiDTO toApiResponse() {
        return new PaymentResponseApiDTO(status, errorCode, transactionId, message);
    }
}
