package com.healthdekho.config;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.InsuranceProduct;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.InsuranceProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
@Component
public class DataSeeder implements CommandLineRunner {
   private final CustomerRepository customerRepository;
   private final InsuranceProductRepository productRepository;
   private final PasswordEncoder passwordEncoder;
   public DataSeeder(CustomerRepository customerRepository,
                     InsuranceProductRepository productRepository,
                     PasswordEncoder passwordEncoder) {
       this.customerRepository = customerRepository;
       this.productRepository = productRepository;
       this.passwordEncoder = passwordEncoder;
   }
   @Override
   public void run(String... args) {
       if (customerRepository.count() == 0) {
           String hashedPassword = passwordEncoder.encode("password123");
           Customer c1 = new Customer();
           c1.setEmail("aarav.sharma@example.com");
           c1.setPasswordHash(hashedPassword);
           c1.setFullName("Aarav Sharma");
           c1.setDateOfBirth(LocalDate.of(1990, 4, 15));
           c1.setPhone("9876501001");
           c1.setStatus("ACTIVE");
           customerRepository.save(c1);
           Customer c2 = new Customer();
           c2.setEmail("meera.iyer@example.com");
           c2.setPasswordHash(hashedPassword);
           c2.setFullName("Meera Iyer");
           c2.setDateOfBirth(LocalDate.of(1985, 9, 22));
           c2.setPhone("9876501002");
           c2.setStatus("ACTIVE");
           customerRepository.save(c2);
           Customer c3 = new Customer();
           c3.setEmail("rohan.verma@example.com");
           c3.setPasswordHash(hashedPassword);
           c3.setFullName("Rohan Verma");
           c3.setDateOfBirth(LocalDate.of(2000, 1, 10));
           c3.setPhone("9876501003");
           c3.setStatus("ACTIVE");
           customerRepository.save(c3);
           System.out.println(">>> Seeded 3 sample customers (password: password123)");
       }
       if (productRepository.count() == 0) {
           InsuranceProduct p1 = new InsuranceProduct();
           p1.setProductCode("HD-TERM-001");
           p1.setPolicyName("HealthDekho Secure Term");
           p1.setPolicyType("TERM");
           p1.setTermMonths(240);
           p1.setPremiumFrequency("MONTHLY");
           p1.setPremiumAmount(new BigDecimal("1250.00"));
           p1.setSumInsured(new BigDecimal("5000000.00"));
           p1.setMinEntryAge(18);
           p1.setMaxEntryAge(60);
           p1.setActive(true);
           productRepository.save(p1);
           InsuranceProduct p2 = new InsuranceProduct();
           p2.setProductCode("HD-HEALTH-001");
           p2.setPolicyName("HealthDekho Family Health");
           p2.setPolicyType("HEALTH");
           p2.setTermMonths(12);
           p2.setPremiumFrequency("YEARLY");
           p2.setPremiumAmount(new BigDecimal("18000.00"));
           p2.setSumInsured(new BigDecimal("1000000.00"));
           p2.setMinEntryAge(18);
           p2.setMaxEntryAge(65);
           p2.setActive(true);
           productRepository.save(p2);
           InsuranceProduct p3 = new InsuranceProduct();
           p3.setProductCode("HD-SAV-001");
           p3.setPolicyName("HealthDekho Smart Savings");
           p3.setPolicyType("SAVINGS");
           p3.setTermMonths(120);
           p3.setPremiumFrequency("QUARTERLY");
           p3.setPremiumAmount(new BigDecimal("7500.00"));
           p3.setSumInsured(new BigDecimal("1500000.00"));
           p3.setMinEntryAge(21);
           p3.setMaxEntryAge(55);
           p3.setActive(true);
           productRepository.save(p3);
           System.out.println(">>> Seeded 3 sample insurance products");
       }
   }
}