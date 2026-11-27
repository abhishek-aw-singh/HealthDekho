package com.healthdekho.controller;
import com.healthdekho.dto.AvailableProductResponse;
import com.healthdekho.dto.CustomerPolicyResponse;
import com.healthdekho.service.CustomerDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.util.List;
@RestController
@RequestMapping("/api/dashboard")
public class CustomerDashboardController {
   private final CustomerDashboardService dashboardService;
   public CustomerDashboardController(CustomerDashboardService dashboardService) {
       this.dashboardService = dashboardService;
   }
   @GetMapping("/policies")
   public ResponseEntity<List<CustomerPolicyResponse>> getMyPolicies(Principal principal) {
       return ResponseEntity.ok(dashboardService.getCustomerPolicies(principal.getName()));
   }
   @GetMapping("/available-products")
   public ResponseEntity<List<AvailableProductResponse>> getAvailableProducts(Principal principal) {
       return ResponseEntity.ok(dashboardService.getAvailableProducts(principal.getName()));
   }
}