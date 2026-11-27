package com.healthdekho.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
public record PremiumPaymentRequest(
   @NotBlank(message = "Policy number is required")
   String policyNumber,
   @NotBlank(message = "Payment method is required")
   String paymentMethod,
   @NotEmpty(message = "At least one installment must be selected")
   @Valid
   List<InstallmentPaymentItem> payments
) {}