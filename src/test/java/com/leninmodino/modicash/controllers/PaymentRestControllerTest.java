package com.leninmodino.modicash.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PaymentRestControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private static String body(String sender, String amount, String currency, String reference) {
        return """
                {"clientReference":"REF-1001","senderAccountNumber":"%s","receiverAccountNumber":"0987654321",
                 "amount":%s,"currency":"%s","reference":"%s"}
                """.formatted(sender, amount, currency, reference);
    }

    @Test
    void approvesAValidPayment() throws Exception {
        mvc.perform(post("/api/p2p-payment").contentType(MediaType.APPLICATION_JSON)
                        .content(body("1234567890", "500", "NAD", "Lunch on me.")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.errorCode").value(nullValue()))
                .andExpect(jsonPath("$.transactionId").value(matchesPattern("TXN-[0-9A-F]{12}")))
                .andExpect(jsonPath("$.clientReference").doesNotExist());
    }

    @ParameterizedTest(name = "{4} -> HTTP {5}")
    @CsvSource({
            "'',         500,  NAD, Lunch,          ERR001, 400",
            "123,        500,  NAD, Lunch,          ERR002, 400",
            "1234567890, 500,  USD, Lunch,          ERR003, 400",
            "1234567890, 0,    NAD, Lunch,          ERR004, 400",
            "1234567890, 2000, NAD, Lunch,          ERR005, 422",
            "1234567890, 100,  NAD, Trigger ERR006, ERR006, 500"
    })
    void answersEachErrorCodeWithItsHttpStatus(String sender, String amount, String currency, String reference,
                                               String errorCode, int httpStatus) throws Exception {
        mvc.perform(post("/api/p2p-payment").contentType(MediaType.APPLICATION_JSON)
                        .content(body(sender, amount, currency, reference)))
                .andExpect(status().is(httpStatus))
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.errorCode").value(errorCode))
                .andExpect(jsonPath("$.transactionId").value(nullValue()));
    }

    @Test
    void treatsAMissingReferenceAsErr001() throws Exception {
        mvc.perform(post("/api/p2p-payment").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientReference":"REF-1","senderAccountNumber":"1234567890",
                                 "receiverAccountNumber":"0987654321","amount":10,"currency":"NAD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("ERR001"));
    }

    @Test
    void treatsAnUnreadableBodyAsErr001() throws Exception {
        mvc.perform(post("/api/p2p-payment").contentType(MediaType.APPLICATION_JSON)
                        .content(body("1234567890", "\"lots\"", "NAD", "Lunch")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.errorCode").value("ERR001"));
    }
}
