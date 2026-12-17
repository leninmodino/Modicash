package com.leninmodino.modicash.controllers;

import com.leninmodino.modicash.dtos.PaymentRequestDTO;
import com.leninmodino.modicash.dtos.PaymentResponseDTO;
import com.leninmodino.modicash.services.PaymentService;
import com.leninmodino.modicash.utils.ClientReferenceGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("paymentRequest", new PaymentRequestDTO(
                ClientReferenceGenerator.generate(), "", "", null, "NAD", ""
        ));
        return "paymentForm";
    }

    /**
     * Every outcome, success or error code, is shown in the result dialog on the form.
     * Taking the BindingResult stops a field that cannot be converted (an amount of "abc")
     * from failing the whole request: the amount is treated as missing and reported as ERR001.
     */
    @PostMapping("/submitPayment")
    public String submitPayment(@ModelAttribute("paymentRequest") PaymentRequestDTO request,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            // Spring still builds the request (with the bad field as null) but leaves a null
            // target in the model, so the form would have nothing to redisplay.
            model.addAttribute("paymentRequest", request);
        }
        PaymentResponseDTO response = paymentService.processPayment(request);
        model.addAttribute("response", response);
        return "paymentForm";
    }
}
