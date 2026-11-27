package com.healthdekho.service;
import com.healthdekho.dto.PolicyRegistrationRequest;
import com.healthdekho.dto.PolicyRegistrationResponse;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.CustomerPolicy;
import com.healthdekho.entity.InsuranceProduct;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.exception.BusinessRuleException;
import com.healthdekho.exception.ResourceNotFoundException;
import com.healthdekho.repository.AiRecommendationItemRepository;
import com.healthdekho.repository.CustomerPolicyRepository;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.InsuranceProductRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
@Service
public class PolicyRegistrationService {
   private final CustomerRepository customerRepository;
   private final InsuranceProductRepository productRepository;
   private final CustomerPolicyRepository policyRepository;
   private final PremiumInstallmentRepository installmentRepository;
   private final AiRecommendationItemRepository recommendationItemRepository;
   public PolicyRegistrationService(CustomerRepository customerRepository,
                                    InsuranceProductRepository productRepository,
                                    CustomerPolicyRepository policyRepository,
                                    PremiumInstallmentRepository installmentRepository,
                                    AiRecommendationItemRepository recommendationItemRepository) {
       this.customerRepository = customerRepository;
       this.productRepository = productRepository;
       this.policyRepository = policyRepository;
       this.installmentRepository = installmentRepository;
       this.recommendationItemRepository = recommendationItemRepository;
   }
   @Transactional
   public PolicyRegistrationResponse registerPolicy(String email, PolicyRegistrationRequest request) {
       Customer customer = customerRepository.findByEmail(email)
               .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + email));
       InsuranceProduct product = productRepository.findById(request.productId())
               .orElseThrow(() -> new ResourceNotFoundException("Insurance product not found: " + request.productId()));
       if (!Boolean.TRUE.equals(product.getActive())) {
           throw new BusinessRuleException("Selected insurance product is not active.");
       }
       // 1. Validate DOB and Entry Age
       LocalDate today = LocalDate.now();
       if (customer.getDateOfBirth().isAfter(today)) {
           throw new BusinessRuleException("Customer date of birth cannot be in the future.");
       }
       int age = Period.between(customer.getDateOfBirth(), today).getYears();
       if (age < product.getMinEntryAge() || age > product.getMaxEntryAge()) {
           throw new BusinessRuleException(
                   "Customer age (" + age + ") is outside eligible entry age range ("
                           + product.getMinEntryAge() + "-" + product.getMaxEntryAge() + ").");
       }
       // 2. Prevent duplicate registration
       if (policyRepository.existsByCustomer_CustomerIdAndProduct_ProductId(
               customer.getCustomerId(), product.getProductId())) {
           throw new BusinessRuleException("You have already registered for this insurance product.");
       }
       // 3. Validate positive financial/term values
       if (product.getPremiumAmount().compareTo(BigDecimal.ZERO) <= 0
               || product.getSumInsured().compareTo(BigDecimal.ZERO) <= 0
               || product.getTermMonths() <= 0) {
           throw new BusinessRuleException("Product premium, sum insured, and term must be positive.");
       }
       // 4. Calculate dates and total premium payable
       LocalDate startDate = (request.startDate() != null) ? request.startDate() : today;
       LocalDate maturityDate = startDate.plusMonths(product.getTermMonths());
       if (!maturityDate.isAfter(startDate)) {
           throw new BusinessRuleException("Policy maturity date must be after start date.");
       }
       int intervalMonths = switch (product.getPremiumFrequency().toUpperCase()) {
           case "MONTHLY" -> 1;
           case "QUARTERLY" -> 3;
           case "HALF_YEARLY", "HALF-YEARLY" -> 6;
           case "YEARLY" -> 12;
           default -> throw new BusinessRuleException("Unsupported premium frequency: " + product.getPremiumFrequency());
       };
       int totalInstallments = product.getTermMonths() / intervalMonths;
       BigDecimal totalPremiumPayable = product.getPremiumAmount()
               .multiply(BigDecimal.valueOf(totalInstallments));
       // 5. Save CustomerPolicy
       String policyNumber = "HDP-" + today.getYear() + "-"
               + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
       CustomerPolicy policy = new CustomerPolicy();
       policy.setPolicyNumber(policyNumber);
       policy.setCustomer(customer);
       policy.setProduct(product);
       policy.setStartDate(startDate);
       policy.setMaturityDate(maturityDate);
       policy.setPremiumFrequency(product.getPremiumFrequency());
       policy.setPremiumAmount(product.getPremiumAmount());
       policy.setSumInsured(product.getSumInsured());
       policy.setTotalPremiumPayable(totalPremiumPayable);
       policy.setStatus("ACTIVE");
       CustomerPolicy savedPolicy = policyRepository.save(policy);
       // 6. Generate and save PremiumInstallment schedule
       List<PremiumInstallment> installments = IntStream.rangeClosed(1, totalInstallments)
               .mapToObj(num -> {
                   LocalDate dueDate = startDate.plusMonths((long) (num - 1) * intervalMonths);
                   PremiumInstallment inst = new PremiumInstallment();
                   inst.setPolicy(savedPolicy);
                   inst.setInstallmentNumber(num);
                   inst.setDueDate(dueDate);
                   inst.setGracePeriodEndDate(dueDate.plusMonths(1));
                   inst.setScheduledAmount(product.getPremiumAmount());
                   inst.setPaidAmount(BigDecimal.ZERO);
                   inst.setPaymentStatus("PENDING");
                   return inst;
               })
               .toList();
       installmentRepository.saveAll(installments);
       // 7. Mark AI recommendation item as selected (if registered from AI recommendations)
       if (request.recommendationItemId() != null) {
           recommendationItemRepository.findById(request.recommendationItemId())
                   .ifPresent(item -> {
                       item.setSelectedForRegistration(true);
                       recommendationItemRepository.save(item);
                   });
       }
       return new PolicyRegistrationResponse(
               savedPolicy.getPolicyId(),
               savedPolicy.getPolicyNumber(),
               product.getPolicyName(),
               savedPolicy.getStartDate(),
               savedPolicy.getMaturityDate(),
               savedPolicy.getTotalPremiumPayable(),
               installments.size(),
               "Policy registered successfully!"
       );
   }
}