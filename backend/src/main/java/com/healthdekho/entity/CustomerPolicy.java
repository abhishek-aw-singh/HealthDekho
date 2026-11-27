package com.healthdekho.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
@Entity
@Table(
   name = "customer_policy",
   uniqueConstraints = {
       @UniqueConstraint(name = "uq_customer_product", columnNames = {"customer_id", "product_id"})
   },
   indexes = {
       @Index(name = "idx_customer_policy_customer_id", columnList = "customer_id"),
       @Index(name = "idx_customer_policy_status", columnList = "status")
   }
)
public class CustomerPolicy {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   @Column(name = "policy_id")
   private Long policyId;
   @Column(name = "policy_number", nullable = false, unique = true)
   private String policyNumber;
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "customer_id", nullable = false)
   private Customer customer;
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "product_id", nullable = false)
   private InsuranceProduct product;
   @Column(name = "start_date", nullable = false)
   private LocalDate startDate;
   @Column(name = "maturity_date", nullable = false)
   private LocalDate maturityDate;
   @Column(name = "premium_frequency", nullable = false)
   private String premiumFrequency;
   @Column(name = "premium_amount", nullable = false, precision = 19, scale = 2)
   private BigDecimal premiumAmount;
   @Column(name = "sum_insured", nullable = false, precision = 19, scale = 2)
   private BigDecimal sumInsured;
   @Column(name = "total_premium_payable", nullable = false, precision = 19, scale = 2)
   private BigDecimal totalPremiumPayable;
   @Column(name = "status", nullable = false)
   private String status = "ACTIVE";
   @Column(name = "created_at", nullable = false, updatable = false)
   private OffsetDateTime createdAt;
   @PrePersist
   protected void onCreate() {
       this.createdAt = OffsetDateTime.now();
   }
   // Getters and Setters
   public Long getPolicyId() { return policyId; }
   public void setPolicyId(Long policyId) { this.policyId = policyId; }
   public String getPolicyNumber() { return policyNumber; }
   public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
   public Customer getCustomer() { return customer; }
   public void setCustomer(Customer customer) { this.customer = customer; }
   public InsuranceProduct getProduct() { return product; }
   public void setProduct(InsuranceProduct product) { this.product = product; }
   public LocalDate getStartDate() { return startDate; }
   public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
   public LocalDate getMaturityDate() { return maturityDate; }
   public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }
   public String getPremiumFrequency() { return premiumFrequency; }
   public void setPremiumFrequency(String premiumFrequency) { this.premiumFrequency = premiumFrequency; }
   public BigDecimal getPremiumAmount() { return premiumAmount; }
   public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }
   public BigDecimal getSumInsured() { return sumInsured; }
   public void setSumInsured(BigDecimal sumInsured) { this.sumInsured = sumInsured; }
   public BigDecimal getTotalPremiumPayable() { return totalPremiumPayable; }
   public void setTotalPremiumPayable(BigDecimal totalPremiumPayable) { this.totalPremiumPayable = totalPremiumPayable; }
   public String getStatus() { return status; }
   public void setStatus(String status) { this.status = status; }
   public OffsetDateTime getCreatedAt() { return createdAt; }
   public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
