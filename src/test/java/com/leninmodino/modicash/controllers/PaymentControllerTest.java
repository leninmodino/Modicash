package com.leninmodino.modicash.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PaymentControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void showsTheFormWithAFreshClientReference() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("P2P Payment Form")))
                .andExpect(content().string(containsString("value=\"REF-")));
    }

    @Test
    void showsASuccessfulPaymentInTheResultDialog() throws Exception {
        mvc.perform(post("/submitPayment")
                        .param("clientReference", "REF-UI-1")
                        .param("senderAccountNumber", "1234567890")
                        .param("receiverAccountNumber", "0987654321")
                        .param("amount", "99.99")
                        .param("currency", "NAD")
                        .param("reference", "Groceries"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SUCCESS")))
                .andExpect(content().string(containsString("REF-UI-1")));
    }

    @Test
    void showsAnErrorCodeInsteadOfFailingWhenTheAmountIsNotANumber() throws Exception {
        mvc.perform(post("/submitPayment")
                        .param("clientReference", "REF-UI-2")
                        .param("senderAccountNumber", "1234567890")
                        .param("receiverAccountNumber", "0987654321")
                        .param("amount", "abc")
                        .param("currency", "NAD")
                        .param("reference", "Groceries"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ERR001")))
                .andExpect(content().string(containsString("Missing required field")));
    }
}
