package com.healthdekho.dto;
import java.math.BigDecimal;
public record AiRecommendationItemResponse(
   Long recommendationItemId,
   Long productId,
   String productCode,
   String policyName,
   String policyType,
   Integer termMonths,
   BigDecimal sumInsured,
   String premiumFrequency,
   BigDecimal premiumAmount,
   String recommendationReason,
   String suitability,
   Integer rankOrder
) {}