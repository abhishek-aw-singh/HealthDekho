package com.healthdekho.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
@Entity
@Table(
   name = "customer",
   indexes = {
       @Index(name = "idx_customer_status", columnList = "status")
   }
)
public class Customer {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   @Column(name = "customer_id")
   private Long customerId;
   @Column(name = "email", nullable = false, unique = true)
   private String email;
   @Column(name = "password_hash", nullable = false)
   private String passwordHash;
   @Column(name = "full_name", nullable = false)
   private String fullName;
   @Column(name = "date_of_birth", nullable = false)
   private LocalDate dateOfBirth;
   @Column(name = "phone", nullable = false)
   private String phone;
   @Column(name = "status", nullable = false)
   private String status = "ACTIVE";
   @Column(name = "created_at", nullable = false, updatable = false)
   private OffsetDateTime createdAt;
   @Column(name = "updated_at", nullable = false)
   private OffsetDateTime updatedAt;
   @PrePersist
   protected void onCreate() {
       OffsetDateTime now = OffsetDateTime.now();
       this.createdAt = now;
       this.updatedAt = now;
   }
   @PreUpdate
   protected void onUpdate() {
       this.updatedAt = OffsetDateTime.now();
   }
   // Getters and Setters
   public Long getCustomerId() { return customerId; }
   public void setCustomerId(Long customerId) { this.customerId = customerId; }
   public String getEmail() { return email; }
   public void setEmail(String email) { this.email = email; }
   public String getPasswordHash() { return passwordHash; }
   public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
   public String getFullName() { return fullName; }
   public void setFullName(String fullName) { this.fullName = fullName; }
   public LocalDate getDateOfBirth() { return dateOfBirth; }
   public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
   public String getPhone() { return phone; }
   public void setPhone(String phone) { this.phone = phone; }
   public String getStatus() { return status; }
   public void setStatus(String status) { this.status = status; }
   public OffsetDateTime getCreatedAt() { return createdAt; }
   public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
   public OffsetDateTime getUpdatedAt() { return updatedAt; }
   public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
