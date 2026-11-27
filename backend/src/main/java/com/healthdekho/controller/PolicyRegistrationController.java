package com.healthdekho.controller;
import com.healthdekho.dto.PolicyRegistrationRequest;
import com.healthdekho.dto.PolicyRegistrationResponse;
import com.healthdekho.service.PolicyRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@RestController
@RequestMapping("/api/policies")
public class PolicyRegistrationController {
   private final PolicyRegistrationService registrationService;
   public PolicyRegistrationController(PolicyRegistrationService registrationService) {
       this.registrationService = registrationService;
   }
   @PostMapping("/register")
   public ResponseEntity<PolicyRegistrationResponse> registerPolicy(
           Principal principal,
           @Valid @RequestBody PolicyRegistrationRequest request) {
       PolicyRegistrationResponse response = registrationService.registerPolicy(principal.getName(), request);
       return ResponseEntity.status(HttpStatus.CREATED).body(response);
   }
}