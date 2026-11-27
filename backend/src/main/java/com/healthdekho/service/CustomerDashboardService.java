package com.healthdekho.service;
import com.healthdekho.dto.AvailableProductResponse;
import com.healthdekho.dto.CustomerPolicyResponse;
import com.healthdekho.entity.Customer;
import com.healthdekho.exception.ResourceNotFoundException;
import com.healthdekho.repository.CustomerPolicyRepository;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.InsuranceProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
@Service
@Transactional(readOnly = true)
public class CustomerDashboardService {
   private final CustomerRepository customerRepository;
   private final CustomerPolicyRepository policyRepository;
   private final InsuranceProductRepository productRepository;
   public CustomerDashboardService(CustomerRepository customerRepository,
                                   CustomerPolicyRepository policyRepository,
                                   InsuranceProductRepository productRepository) {
       this.customerRepository = customerRepository;
       this.policyRepository = policyRepository;
       this.productRepository = productRepository;
   }
   public List<CustomerPolicyResponse> getCustomerPolicies(String email) {
       Customer customer = getCustomerByEmail(email);
       return policyRepository.findByCustomer_CustomerId(customer.getCustomerId())
               .stream()
               .map(policy -> new CustomerPolicyResponse(
                       policy.getPolicyId(),
                       policy.getPolicyNumber(),
                       policy.getProduct().getPolicyName(),
                       policy.getProduct().getPolicyType(),
                       policy.getProduct().getTermMonths(),
                       policy.getStartDate(),
                       policy.getMaturityDate(),
                       policy.getPremiumFrequency(),
                       policy.getPremiumAmount(),
                       policy.getSumInsured(),
                       policy.getTotalPremiumPayable(),
                       policy.getStatus()
               ))
               .toList();
   }
   public List<AvailableProductResponse> getAvailableProducts(String email) {
       Customer customer = getCustomerByEmail(email);
       Set<Long> registeredProductIds = policyRepository
               .findByCustomer_CustomerId(customer.getCustomerId())
               .stream()
               .map(policy -> policy.getProduct().getProductId())
               .collect(Collectors.toSet());
       return productRepository.findByActiveTrue()
               .stream()
               .filter(product -> !registeredProductIds.contains(product.getProductId()))
               .map(product -> new AvailableProductResponse(
                       product.getProductId(),
                       product.getProductCode(),
                       product.getPolicyName(),
                       product.getPolicyType(),
                       product.getTermMonths(),
                       product.getSumInsured(),
                       product.getPremiumFrequency(),
                       product.getPremiumAmount(),
                       product.getMinEntryAge(),
                       product.getMaxEntryAge()
               ))
               .toList();
   }
   private Customer getCustomerByEmail(String email) {
       return customerRepository.findByEmail(email)
               .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + email));
   }
}