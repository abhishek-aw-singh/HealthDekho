package com.healthdekho.controller;

import com.healthdekho.dto.PolicyPaymentDetailsResponse;

import com.healthdekho.dto.PremiumPaymentRequest;

import com.healthdekho.dto.PremiumPaymentResponse;

import com.healthdekho.service.PremiumPaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController

@RequestMapping("/api/payments")

public class PremiumPaymentController {

    private final PremiumPaymentService paymentService;

    public PremiumPaymentController(PremiumPaymentService paymentService) {

        this.paymentService = paymentService;

    }

    @GetMapping("/policy/{policyNumber}")

    public ResponseEntity<PolicyPaymentDetailsResponse> getPolicyDetails(@PathVariable String policyNumber) {

        return ResponseEntity.ok(paymentService.getPolicyPaymentDetails(policyNumber));

    }

    @PostMapping("/pay")

    public ResponseEntity<PremiumPaymentResponse> payPremiums(@Valid @RequestBody PremiumPaymentRequest request) {

        return ResponseEntity.ok(paymentService.processPayments(request));

    }

}
 