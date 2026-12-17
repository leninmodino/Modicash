package com.leninmodino.modicash.services.validation;

import com.leninmodino.modicash.domain.PaymentError;
import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The payment rules, checked in the order the error codes are numbered.
 * The first rule a request breaks decides its error code.
 */
@Component
public class PaymentValidator {

    public static final String SUPPORTED_CURRENCY = "NAD";
    public static final BigDecimal TRANSACTION_LIMIT = new BigDecimal("1000.00");
    public static final int MAX_REFERENCE_LENGTH = 50;

    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\d{10,}");

    public Optional<PaymentError> validate(PaymentRequestDTO request) {
        if (isBlank(request.clientReference())
                || isBlank(request.senderAccountNumber())
                || isBlank(request.receiverAccountNumber())
                || request.amount() == null
                || isBlank(request.currency())
                || isBlank(request.reference())
                || request.reference().length() > MAX_REFERENCE_LENGTH) {
            return Optional.of(PaymentError.ERR001);
        }
        if (!ACCOUNT_NUMBER.matcher(request.senderAccountNumber()).matches()
                || !ACCOUNT_NUMBER.matcher(request.receiverAccountNumber()).matches()) {
            return Optional.of(PaymentError.ERR002);
        }
        if (!SUPPORTED_CURRENCY.equals(request.currency())) {
            return Optional.of(PaymentError.ERR003);
        }
        if (request.amount().signum() <= 0 || request.amount().stripTrailingZeros().scale() > 2) {
            return Optional.of(PaymentError.ERR004);
        }
        if (request.amount().compareTo(TRANSACTION_LIMIT) > 0) {
            return Optional.of(PaymentError.ERR005);
        }
        return Optional.empty();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
