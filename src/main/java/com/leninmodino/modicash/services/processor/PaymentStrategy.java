package com.leninmodino.modicash.services.processor;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;

public interface PaymentStrategy {
    PaymentResponseDTO process(PaymentRequestDTO request);
}