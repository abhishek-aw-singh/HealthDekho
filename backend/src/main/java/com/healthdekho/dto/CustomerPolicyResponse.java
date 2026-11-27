package com.healthdekho.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
public record CustomerPolicyResponse(
   Long policyId,
   String policyNumber,
   String policyName,
   String policyType,
   Integer termMonths,
   LocalDate startDate,
   LocalDate maturityDate,
   String premiumFrequency,
   BigDecimal premiumAmount,
   BigDecimal sumInsured,
   BigDecimal totalPremiumPayable,
   String status
) {}