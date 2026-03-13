package com.leninmodino.modicash.dtos;


public record PaymentResponseDTO(
        String status,
        String errorCode,
        String transactionId,
        String clientReference,
        String message
) {}