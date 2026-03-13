package com.leninmodino.modicash.dtos;

public record PaymentResponseApiDTO(
        String status,
        String errorCode,
        String transactionId,
        String message
) {}