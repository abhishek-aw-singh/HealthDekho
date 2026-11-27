package com.healthdekho.service;
import com.healthdekho.dto.PolicySearchResponse;
import com.healthdekho.entity.CustomerPolicy;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.exception.BusinessRuleException;
import com.healthdekho.repository.CustomerPolicyRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
@Transactional(readOnly = true)
public class PolicySearchService {
   private final CustomerPolicyRepository policyRepository;
   private final PremiumInstallmentRepository installmentRepository;
   public PolicySearchService(CustomerPolicyRepository policyRepository,
                              PremiumInstallmentRepository installmentRepository) {
       this.policyRepository = policyRepository;
       this.installmentRepository = installmentRepository;
   }
   public Page<PolicySearchResponse> searchPolicies(String policyNumber,
                                                    String customerName,
                                                    LocalDate dateOfBirth,
                                                    int page,
                                                    int size) {
       boolean hasPolicyNumber = policyNumber != null && !policyNumber.isBlank();
       boolean hasCustomerName = customerName != null && !customerName.isBlank();
       boolean hasDob = dateOfBirth != null;
       // 1. Validate search criteria
       if (!hasPolicyNumber && !hasCustomerName) {
           throw new BusinessRuleException(
                   "Please provide a Policy Identifier, Customer Name, or Policy Identifier with Date of Birth.");
       }
       if (hasDob && !hasPolicyNumber) {
           throw new BusinessRuleException(
                   "Date of Birth search must be combined with a Policy Identifier.");
       }
       Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
       Page<CustomerPolicy> policyPage;
       // 2. Execute matching Spring Data JPA paginated query
       if (hasPolicyNumber && hasDob) {
           policyPage = policyRepository
                   .findByPolicyNumberContainingIgnoreCaseAndCustomer_DateOfBirth(
                           policyNumber.trim(), dateOfBirth, pageable);
       } else if (hasPolicyNumber) {
           policyPage = policyRepository
                   .findByPolicyNumberContainingIgnoreCase(policyNumber.trim(), pageable);
       } else {
           policyPage = policyRepository
                   .findByCustomer_FullNameContainingIgnoreCase(customerName.trim(), pageable);
       }
       // 3. Transform entities to DTOs using Stream API & Collectors.groupingBy
       List<PolicySearchResponse> results = policyPage.getContent().stream()
               .map(this::toSearchResponse)
               .toList();
       return new PageImpl<>(results, pageable, policyPage.getTotalElements());
   }
   private PolicySearchResponse toSearchResponse(CustomerPolicy policy) {
       List<PremiumInstallment> installments =
               installmentRepository.findByPolicy_PolicyIdOrderByInstallmentNumberAsc(policy.getPolicyId());
       BigDecimal totalPaid = installments.stream()
               .map(PremiumInstallment::getPaidAmount)
               .reduce(BigDecimal.ZERO, BigDecimal::add);
       BigDecimal remaining = policy.getTotalPremiumPayable().subtract(totalPaid).max(BigDecimal.ZERO);
       Map<String, Long> statusCounts = installments.stream()
               .collect(Collectors.groupingBy(PremiumInstallment::getPaymentStatus, Collectors.counting()));
       String paymentStatus;
       if (!installments.isEmpty() && statusCounts.getOrDefault("PAID", 0L) == installments.size()) {
           paymentStatus = "FULLY_PAID";
       } else if (statusCounts.getOrDefault("OVERDUE", 0L) > 0) {
           paymentStatus = "OVERDUE";
       } else if (totalPaid.compareTo(BigDecimal.ZERO) > 0) {
           paymentStatus = "PARTIALLY_PAID";
       } else {
           paymentStatus = "PENDING";
       }
       return new PolicySearchResponse(
               policy.getPolicyNumber(),
               policy.getCustomer().getFullName(),
               policy.getCustomer().getDateOfBirth(),
               policy.getProduct().getPolicyName(),
               policy.getProduct().getPolicyType(),
               policy.getStartDate(),
               policy.getMaturityDate(),
               policy.getTotalPremiumPayable(),
               paymentStatus,
               totalPaid,
               remaining
       );
   }
}