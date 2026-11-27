package com.healthdekho.dto;
import java.time.LocalDate;
public record CustomerProfileResponse(
   Long customerId,
   String email,
   String fullName,
   LocalDate dateOfBirth,
   String phone,
   String status
) {}