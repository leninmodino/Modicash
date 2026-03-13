package com.leninmodino.modicash.services;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.processor.PaymentStrategy;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentStrategy paymentStrategy;

    public PaymentService(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public PaymentResponseDTO processPayment(PaymentRequestDTO request) {
        return paymentStrategy.process(request);
    }
}