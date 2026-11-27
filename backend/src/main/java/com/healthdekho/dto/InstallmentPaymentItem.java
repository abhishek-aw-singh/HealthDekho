package com.healthdekho.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record InstallmentPaymentItem(
   @NotNull(message = "Installment ID is required")
   Long installmentId,
   @NotNull(message = "Amount paid is required")
   @DecimalMin(value = "0.01", message = "Amount paid must be greater than 0")
   BigDecimal amountPaid
) {}