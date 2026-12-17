package com.leninmodino.modicash.domain;

import org.springframework.http.HttpStatus;

/**
 * Every way a payment can fail, with the message and HTTP status the API returns for it.
 */
public enum PaymentError {

    ERR001("Missing required field", HttpStatus.BAD_REQUEST),
    ERR002("Invalid account number format", HttpStatus.BAD_REQUEST),
    ERR003("Invalid currency", HttpStatus.BAD_REQUEST),
    ERR004("Invalid amount", HttpStatus.BAD_REQUEST),
    ERR005("Amount exceeds transaction limit", HttpStatus.UNPROCESSABLE_CONTENT),
    ERR006("Internal processing error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus httpStatus;

    PaymentError(String message, HttpStatus httpStatus) {
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String message() {
        return message;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
