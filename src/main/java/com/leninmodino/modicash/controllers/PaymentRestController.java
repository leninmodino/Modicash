package com.leninmodino.modicash.controllers;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.dtos.PaymentResponseApiDTO;
import com.leninmodino.modicash.services.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/p2p-payment")
    public ResponseEntity<PaymentResponseApiDTO> processPayment(@Valid @RequestBody PaymentRequestDTO request) {
        PaymentResponseDTO response = paymentService.processPayment(request);

        HttpStatus status;
        switch (response.errorCode() != null ? response.errorCode() : "") {
            case "ERR001", "ERR002", "ERR003", "ERR004" -> status = HttpStatus.BAD_REQUEST;
            case "ERR005" -> status = HttpStatus.PAYMENT_REQUIRED;
            case "ERR006" -> status = HttpStatus.INTERNAL_SERVER_ERROR;
            default -> status = HttpStatus.OK;
        }

        // Map to API DTO (exclude clientReference)
        PaymentResponseApiDTO apiResponse = new PaymentResponseApiDTO(
                response.status(),
                response.errorCode(),
                response.transactionId(),
                response.message()
        );

        return new ResponseEntity<>(apiResponse, status);
    }
}