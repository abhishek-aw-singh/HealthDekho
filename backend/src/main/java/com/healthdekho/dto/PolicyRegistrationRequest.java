package com.healthdekho.dto;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
public record PolicyRegistrationRequest(
   @NotNull(message = "Product ID is required")
   Long productId,
   LocalDate startDate,
   Long recommendationItemId
) {}