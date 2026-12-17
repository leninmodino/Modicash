package com.leninmodino.modicash.controllers;

import com.leninmodino.modicash.domain.PaymentError;
import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseApiDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PaymentRestController {

    private final PaymentService paymentService;

    public PaymentRestController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/p2p-payment")
    public ResponseEntity<PaymentResponseApiDTO> processPayment(@RequestBody PaymentRequestDTO request) {
        PaymentResponseDTO response = paymentService.processPayment(request);
        HttpStatus status = response.isSuccess()
                ? HttpStatus.OK
                : PaymentError.valueOf(response.errorCode()).httpStatus();
        return ResponseEntity.status(status).body(response.toApiResponse());
    }

    /** A body that is not valid JSON, or has a field of the wrong type, is answered with ERR001 too. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<PaymentResponseApiDTO> handleUnreadableBody() {
        PaymentResponseDTO response = PaymentResponseDTO.failure(PaymentError.ERR001, null);
        return ResponseEntity.status(PaymentError.ERR001.httpStatus()).body(response.toApiResponse());
    }
}
