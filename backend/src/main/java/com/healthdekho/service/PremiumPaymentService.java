package com.healthdekho.service;
import com.healthdekho.dto.*;
import com.healthdekho.entity.CustomerPolicy;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.entity.PremiumPayment;
import com.healthdekho.exception.BusinessRuleException;
import com.healthdekho.exception.ResourceNotFoundException;
import com.healthdekho.repository.CustomerPolicyRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import com.healthdekho.repository.PremiumPaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
@Service
public class PremiumPaymentService {
   private static final BigDecimal PENALTY_RATE = new BigDecimal("0.10");
   private final CustomerPolicyRepository policyRepository;
   private final PremiumInstallmentRepository installmentRepository;
   private final PremiumPaymentRepository paymentRepository;
   public PremiumPaymentService(CustomerPolicyRepository policyRepository,
                                PremiumInstallmentRepository installmentRepository,
                                PremiumPaymentRepository paymentRepository) {
       this.policyRepository = policyRepository;
       this.installmentRepository = installmentRepository;
       this.paymentRepository = paymentRepository;
   }
   @Transactional(readOnly = true)
   public PolicyPaymentDetailsResponse getPolicyPaymentDetails(String policyNumber) {
       CustomerPolicy policy = policyRepository.findByPolicyNumber(policyNumber)
               .orElseThrow(() -> new ResourceNotFoundException("Policy not found: " + policyNumber));
       LocalDate today = LocalDate.now();
       List<PremiumInstallment> installments =
               installmentRepository.findByPolicy_PolicyIdOrderByInstallmentNumberAsc(policy.getPolicyId());
       List<InstallmentResponse> installmentDtos = installments.stream()
               .map(inst -> toInstallmentResponse(inst, today))
               .toList();
       BigDecimal totalPaid = installments.stream()
               .map(PremiumInstallment::getPaidAmount)
               .reduce(BigDecimal.ZERO, BigDecimal::add);
       BigDecimal totalRemaining = policy.getTotalPremiumPayable().subtract(totalPaid).max(BigDecimal.ZERO);
       return new PolicyPaymentDetailsResponse(
               policy.getPolicyId(),
               policy.getPolicyNumber(),
               policy.getCustomer().getFullName(),
               policy.getProduct().getPolicyName(),
               policy.getProduct().getTermMonths(),
               policy.getStartDate(),
               policy.getMaturityDate(),
               policy.getTotalPremiumPayable(),
               totalPaid,
               totalRemaining,
               policy.getStatus(),
               installmentDtos
       );
   }
   @Transactional
   public PremiumPaymentResponse processPayments(PremiumPaymentRequest request) {
       CustomerPolicy policy = policyRepository.findByPolicyNumber(request.policyNumber())
               .orElseThrow(() -> new ResourceNotFoundException("Policy not found: " + request.policyNumber()));
       LocalDate today = LocalDate.now();
       BigDecimal totalPaidNow = BigDecimal.ZERO;
       BigDecimal totalPenaltyNow = BigDecimal.ZERO;
       List<String> txRefs = new ArrayList<>();
       for (InstallmentPaymentItem item : request.payments()) {
           PremiumInstallment inst = installmentRepository.findById(item.installmentId())
                   .orElseThrow(() -> new ResourceNotFoundException(
                           "Installment not found: " + item.installmentId()));
           if (!inst.getPolicy().getPolicyId().equals(policy.getPolicyId())) {
               throw new BusinessRuleException("Installment " + item.installmentId()
                       + " does not belong to policy " + policy.getPolicyNumber());
           }
           if ("PAID".equalsIgnoreCase(inst.getPaymentStatus())) {
               throw new BusinessRuleException("Installment #" + inst.getInstallmentNumber()
                       + " is already paid. Duplicate payments are not allowed.");
           }
           BigDecimal baseRemaining = inst.getScheduledAmount().subtract(inst.getPaidAmount());
           boolean isPastGrace = today.isAfter(inst.getGracePeriodEndDate());
           BigDecimal penalty = isPastGrace
                   ? baseRemaining.multiply(PENALTY_RATE).setScale(2, RoundingMode.HALF_UP)
                   : BigDecimal.ZERO;
           BigDecimal maxAllowedPayment = baseRemaining.add(penalty);
           if (item.amountPaid().compareTo(maxAllowedPayment) > 0) {
               throw new BusinessRuleException("Payment for installment #" + inst.getInstallmentNumber()
                       + " (" + item.amountPaid() + ") exceeds outstanding amount (" + maxAllowedPayment + ").");
           }
           // Apply payment: penalty is covered first, then principal
           BigDecimal appliedPenalty = item.amountPaid().min(penalty);
           BigDecimal appliedPrincipal = item.amountPaid().subtract(appliedPenalty);
           inst.setPaidAmount(inst.getPaidAmount().add(appliedPrincipal));
           // Java 21 switch expression for payment status processing
           String newStatus = switch (inst.getPaidAmount().compareTo(inst.getScheduledAmount())) {
               case 0, 1 -> "PAID";
               default -> isPastGrace ? "OVERDUE" : "PARTIALLY_PAID";
           };
           inst.setPaymentStatus(newStatus);
           installmentRepository.save(inst);
           // Save immutable payment transaction history
           String txRef = "TXN-HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
           PremiumPayment payment = new PremiumPayment();
           payment.setInstallment(inst);
           payment.setTransactionReference(txRef);
           payment.setPaymentDate(today);
           payment.setAmountPaid(item.amountPaid());
           payment.setPenaltyAmount(appliedPenalty);
           payment.setPaymentMethod(request.paymentMethod().toUpperCase());
           paymentRepository.save(payment);
           txRefs.add(txRef);
           totalPaidNow = totalPaidNow.add(item.amountPaid());
           totalPenaltyNow = totalPenaltyNow.add(appliedPenalty);
       }
       // Recalculate policy totals and mark FULLY_PAID only if all installments are PAID
       List<PremiumInstallment> allInstallments =
               installmentRepository.findByPolicy_PolicyIdOrderByInstallmentNumberAsc(policy.getPolicyId());
       boolean allPaid = allInstallments.stream()
               .allMatch(i -> "PAID".equalsIgnoreCase(i.getPaymentStatus()));
       if (allPaid) {
           policy.setStatus("FULLY_PAID");
           policyRepository.save(policy);
       }
       BigDecimal totalPaidOverall = allInstallments.stream()
               .map(PremiumInstallment::getPaidAmount)
               .reduce(BigDecimal.ZERO, BigDecimal::add);
       BigDecimal totalRemaining = policy.getTotalPremiumPayable().subtract(totalPaidOverall).max(BigDecimal.ZERO);
       return new PremiumPaymentResponse(
               policy.getPolicyNumber(),
               totalPaidNow,
               totalPenaltyNow,
               totalRemaining,
               policy.getStatus(),
               txRefs,
               "Premium payment processed successfully!"
       );
   }
   private InstallmentResponse toInstallmentResponse(PremiumInstallment inst, LocalDate today) {
       BigDecimal remaining = inst.getScheduledAmount().subtract(inst.getPaidAmount()).max(BigDecimal.ZERO);
       boolean isOverdue = !"PAID".equalsIgnoreCase(inst.getPaymentStatus())
&& today.isAfter(inst.getGracePeriodEndDate());
       BigDecimal penalty = isOverdue
               ? remaining.multiply(PENALTY_RATE).setScale(2, RoundingMode.HALF_UP)
               : BigDecimal.ZERO;
       String displayStatus = isOverdue ? "OVERDUE" : inst.getPaymentStatus();
       return new InstallmentResponse(
               inst.getInstallmentId(),
               inst.getInstallmentNumber(),
               YearMonth.from(inst.getDueDate()),
               inst.getScheduledAmount(),
               inst.getPaidAmount(),
               remaining,
               penalty,
               inst.getDueDate(),
               inst.getGracePeriodEndDate(),
               displayStatus
       );
   }
}