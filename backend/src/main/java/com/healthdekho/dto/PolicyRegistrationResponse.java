package com.healthdekho.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
public record PolicyRegistrationResponse(
    Long policyId,
    String policyNumber,
    String policyName,
    LocalDate startDate,
    LocalDate maturityDate,
    BigDecimal totalPremiumPayable,
    int installmentsGenerated,
    String message
) {}
 