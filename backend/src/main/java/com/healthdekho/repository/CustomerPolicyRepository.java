package com.healthdekho.repository;
import com.healthdekho.entity.CustomerPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface CustomerPolicyRepository extends JpaRepository<CustomerPolicy, Long> {
   List<CustomerPolicy> findByCustomer_CustomerId(Long customerId);
   Optional<CustomerPolicy> findByPolicyNumber(String policyNumber);
   boolean existsByCustomer_CustomerIdAndProduct_ProductId(Long customerId, Long productId);
   // For FR-5 Policy Search with Pagination
   Page<CustomerPolicy> findByPolicyNumberContainingIgnoreCase(String policyNumber, Pageable pageable);
   Page<CustomerPolicy> findByCustomer_FullNameContainingIgnoreCase(String fullName, Pageable pageable);
   Page<CustomerPolicy> findByPolicyNumberContainingIgnoreCaseAndCustomer_DateOfBirth(
           String policyNumber, LocalDate dateOfBirth, Pageable pageable);
}
