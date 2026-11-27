package com.healthdekho.dto;
import java.math.BigDecimal;
import java.util.List;
public record PremiumPaymentResponse(
   String policyNumber,
   BigDecimal totalAmountPaidNow,
   BigDecimal totalPenaltyApplied,
   BigDecimal totalRemainingPremium,
   String policyStatus,
   List<String> transactionReferences,
   String message
) {}
