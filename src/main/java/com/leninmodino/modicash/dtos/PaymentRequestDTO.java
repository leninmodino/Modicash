package com.leninmodino.modicash.dtos;

import java.math.BigDecimal;

/**
 * A P2P payment as submitted by the web form or the REST API.
 * Rules are checked by {@link com.leninmodino.modicash.services.validation.PaymentValidator},
 * so that every broken rule maps to one of the documented error codes.
 */
public record PaymentRequestDTO(
        String clientReference,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String currency,
        String reference
) {}
