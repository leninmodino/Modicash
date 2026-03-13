package com.leninmodino.modicash.dtos;

import jakarta.validation.constraints.*;

public record PaymentRequestDTO(
        @NotBlank
        String clientReference,
        String senderAccountNumber,
        String receiverAccountNumber,
        double amount,
        String currency,

        @NotBlank
        @Size(max = 50)
        String reference
) {}