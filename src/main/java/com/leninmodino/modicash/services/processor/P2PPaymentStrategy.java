package com.leninmodino.modicash.services.processor;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.client.MockPaymentClient;
import org.springframework.stereotype.Component;

@Component
public class P2PPaymentStrategy implements PaymentStrategy {

    private final MockPaymentClient mockClient;

    public P2PPaymentStrategy(MockPaymentClient mockClient) {
        this.mockClient = mockClient;
    }

    @Override
    public PaymentResponseDTO process(PaymentRequestDTO request) {
        return mockClient.sendPayment(request);
    }
}