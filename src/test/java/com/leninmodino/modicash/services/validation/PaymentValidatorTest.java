package com.leninmodino.modicash.services.validation;

import com.leninmodino.modicash.domain.PaymentError;
import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentValidatorTest {

    private final PaymentValidator validator = new PaymentValidator();

    static PaymentRequestDTO valid() {
        return new PaymentRequestDTO("REF-1", "1234567890", "0987654321", new BigDecimal("500.00"), "NAD", "Lunch");
    }

    static PaymentRequestDTO withAmount(String amount) {
        return new PaymentRequestDTO("REF-1", "1234567890", "0987654321",
                amount == null ? null : new BigDecimal(amount), "NAD", "Lunch");
    }

    @Test
    void acceptsAValidPayment() {
        assertThat(validator.validate(valid())).isEmpty();
    }

    @Test
    void acceptsExactlyTheTransactionLimit() {
        assertThat(validator.validate(withAmount("1000.00"))).isEmpty();
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("blank client reference", new PaymentRequestDTO(" ", "1234567890", "0987654321", BigDecimal.TEN, "NAD", "Lunch"), PaymentError.ERR001),
                Arguments.of("missing sender", new PaymentRequestDTO("REF-1", null, "0987654321", BigDecimal.TEN, "NAD", "Lunch"), PaymentError.ERR001),
                Arguments.of("blank receiver", new PaymentRequestDTO("REF-1", "1234567890", "", BigDecimal.TEN, "NAD", "Lunch"), PaymentError.ERR001),
                Arguments.of("missing amount", withAmount(null), PaymentError.ERR001),
                Arguments.of("missing currency", new PaymentRequestDTO("REF-1", "1234567890", "0987654321", BigDecimal.TEN, null, "Lunch"), PaymentError.ERR001),
                Arguments.of("blank reference", new PaymentRequestDTO("REF-1", "1234567890", "0987654321", BigDecimal.TEN, "NAD", "  "), PaymentError.ERR001),
                Arguments.of("reference over 50 characters", new PaymentRequestDTO("REF-1", "1234567890", "0987654321", BigDecimal.TEN, "NAD", "x".repeat(51)), PaymentError.ERR001),
                Arguments.of("short sender account", new PaymentRequestDTO("REF-1", "123", "0987654321", BigDecimal.TEN, "NAD", "Lunch"), PaymentError.ERR002),
                Arguments.of("non-numeric receiver account", new PaymentRequestDTO("REF-1", "1234567890", "09876ABCDE", BigDecimal.TEN, "NAD", "Lunch"), PaymentError.ERR002),
                Arguments.of("unsupported currency", new PaymentRequestDTO("REF-1", "1234567890", "0987654321", BigDecimal.TEN, "USD", "Lunch"), PaymentError.ERR003),
                Arguments.of("zero amount", withAmount("0"), PaymentError.ERR004),
                Arguments.of("negative amount", withAmount("-5"), PaymentError.ERR004),
                Arguments.of("fractions of a cent", withAmount("10.005"), PaymentError.ERR004),
                Arguments.of("over the limit", withAmount("1000.01"), PaymentError.ERR005)
        );
    }

    @ParameterizedTest(name = "{0} -> {2}")
    @MethodSource("invalidRequests")
    void rejectsWithTheRightErrorCode(String description, PaymentRequestDTO request, PaymentError expected) {
        assertThat(validator.validate(request)).contains(expected);
    }
}
