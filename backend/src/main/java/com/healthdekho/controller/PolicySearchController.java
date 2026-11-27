package com.healthdekho.controller;
import com.healthdekho.dto.PolicySearchResponse;
import com.healthdekho.service.PolicySearchService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
@RestController
@RequestMapping("/api/policies")
public class PolicySearchController {
   private final PolicySearchService searchService;
   public PolicySearchController(PolicySearchService searchService) {
       this.searchService = searchService;
   }
   @GetMapping("/search")
   public ResponseEntity<Page<PolicySearchResponse>> searchPolicies(
           @RequestParam(required = false) String policyNumber,
           @RequestParam(required = false) String customerName,
           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
           @RequestParam(defaultValue = "0") int page,
           @RequestParam(defaultValue = "10") int size) {
       return ResponseEntity.ok(
               searchService.searchPolicies(policyNumber, customerName, dateOfBirth, page, size));
   }
}