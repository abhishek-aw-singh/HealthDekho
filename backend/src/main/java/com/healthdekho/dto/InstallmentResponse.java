package com.healthdekho.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
public record InstallmentResponse(
   Long installmentId,
   Integer installmentNumber,
   YearMonth paymentPeriod,
   BigDecimal scheduledAmount,
   BigDecimal paidAmount,
   BigDecimal remainingAmount,
   BigDecimal applicablePenalty,
   LocalDate dueDate,
   LocalDate gracePeriodEndDate,
   String paymentStatus
) {}