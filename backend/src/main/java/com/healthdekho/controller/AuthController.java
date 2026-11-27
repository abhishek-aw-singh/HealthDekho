package com.healthdekho.controller;
import com.healthdekho.dto.CustomerProfileResponse;
import com.healthdekho.dto.LoginRequest;
import com.healthdekho.entity.Customer;
import com.healthdekho.exception.BusinessRuleException;
import com.healthdekho.repository.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
   private final CustomerRepository customerRepository;
   private final PasswordEncoder passwordEncoder;
   public AuthController(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
       this.customerRepository = customerRepository;
       this.passwordEncoder = passwordEncoder;
   }
   @PostMapping("/login")
   public ResponseEntity<CustomerProfileResponse> login(@Valid @RequestBody LoginRequest request) {
       Customer customer = customerRepository.findByEmail(request.email())
               .orElseThrow(() -> new BusinessRuleException("Invalid email or password"));
       if (!passwordEncoder.matches(request.password(), customer.getPasswordHash())) {
           throw new BusinessRuleException("Invalid email or password");
       }
       CustomerProfileResponse response = new CustomerProfileResponse(
               customer.getCustomerId(),
               customer.getEmail(),
               customer.getFullName(),
               customer.getDateOfBirth(),
               customer.getPhone(),
               customer.getStatus()
       );
       return ResponseEntity.ok(response);
   }
}