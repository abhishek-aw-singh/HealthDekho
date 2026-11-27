package com.healthdekho.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public record PolicyPaymentDetailsResponse(
    Long policyId,
    String policyNumber,
    String customerName,
    String policyName,
    Integer termMonths,
    LocalDate startDate,
    LocalDate maturityDate,
    BigDecimal totalPremiumPayable,
    BigDecimal totalPremiumPaid,
    BigDecimal totalRemainingPremium,
    String policyStatus,
    List<InstallmentResponse> installments
) {}
 