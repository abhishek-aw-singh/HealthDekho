package com.healthdekho.dto;
import java.time.LocalDate;
public record AiRecommendationRequestDto(
   LocalDate dateOfBirth,
   String insuranceGoals,
   String preferredTerm,
   String preferredPolicyType
) {}