package com.healthdekho.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
@Entity
@Table(
   name = "premium_payment",
   indexes = {
       @Index(name = "idx_premium_payment_installment_id", columnList = "installment_id"),
       @Index(name = "idx_premium_payment_date", columnList = "payment_date")
   }
)
public class PremiumPayment {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   @Column(name = "payment_id")
   private Long paymentId;
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "installment_id", nullable = false)
   private PremiumInstallment installment;
   @Column(name = "transaction_reference", nullable = false, unique = true)
   private String transactionReference;
   @Column(name = "payment_date", nullable = false)
   private LocalDate paymentDate;
   @Column(name = "amount_paid", nullable = false, precision = 19, scale = 2)
   private BigDecimal amountPaid;
   @Column(name = "penalty_amount", nullable = false, precision = 19, scale = 2)
   private BigDecimal penaltyAmount = BigDecimal.ZERO;
   @Column(name = "payment_method", nullable = false)
   private String paymentMethod;
   @Column(name = "created_at", nullable = false, updatable = false)
   private OffsetDateTime createdAt;
   @PrePersist
   protected void onCreate() {
       this.createdAt = OffsetDateTime.now();
   }
   // Getters and Setters
   public Long getPaymentId() { return paymentId; }
   public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
   public PremiumInstallment getInstallment() { return installment; }
   public void setInstallment(PremiumInstallment installment) { this.installment = installment; }
   public String getTransactionReference() { return transactionReference; }
   public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
   public LocalDate getPaymentDate() { return paymentDate; }
   public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
   public BigDecimal getAmountPaid() { return amountPaid; }
   public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
   public BigDecimal getPenaltyAmount() { return penaltyAmount; }
   public void setPenaltyAmount(BigDecimal penaltyAmount) { this.penaltyAmount = penaltyAmount; }
   public String getPaymentMethod() { return paymentMethod; }
   public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
   public OffsetDateTime getCreatedAt() { return createdAt; }
   public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
