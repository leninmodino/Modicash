package com.leninmodino.modicash.controllers;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.PaymentService;
import com.leninmodino.modicash.utils.ClientReferenceGenerator;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("paymentRequest", new PaymentRequestDTO(
                ClientReferenceGenerator.generate(), "", "", 0.0, "NAD", ""
        ));
        return "paymentForm";
    }

    @PostMapping("/submitPayment")
    public String submitPayment(@Valid @ModelAttribute("paymentRequest") PaymentRequestDTO request,
                                Model model) {
        PaymentResponseDTO response = paymentService.processPayment(request);
        model.addAttribute("response", response);
        return "paymentForm"; // Thymeleaf template
    }
}