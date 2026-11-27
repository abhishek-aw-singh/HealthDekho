package com.healthdekho.service;
import com.healthdekho.dto.AiRecommendationItemResponse;
import com.healthdekho.dto.AiRecommendationRequestDto;
import com.healthdekho.dto.AiRecommendationResponse;
import com.healthdekho.entity.*;
import com.healthdekho.exception.BusinessRuleException;
import com.healthdekho.exception.ResourceNotFoundException;
import com.healthdekho.repository.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;
@Service
public class AiRecommendationService {
   private final ChatClient chatClient;
   private final CustomerRepository customerRepository;
   private final InsuranceProductRepository productRepository;
   private final CustomerPolicyRepository policyRepository;
   private final AiRecommendationRequestRepository requestRepository;
   private final AiRecommendationItemRepository itemRepository;
   public AiRecommendationService(ChatClient.Builder chatClientBuilder,
                                  CustomerRepository customerRepository,
                                  InsuranceProductRepository productRepository,
                                  CustomerPolicyRepository policyRepository,
                                  AiRecommendationRequestRepository requestRepository,
                                  AiRecommendationItemRepository itemRepository) {
       this.chatClient = chatClientBuilder.build();
       this.customerRepository = customerRepository;
       this.productRepository = productRepository;
       this.policyRepository = policyRepository;
       this.requestRepository = requestRepository;
       this.itemRepository = itemRepository;
   }
   @Transactional
   public AiRecommendationResponse generateRecommendations(String email, AiRecommendationRequestDto input) {
       Customer customer = customerRepository.findByEmail(email)
               .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + email));
       LocalDate dob = (input.dateOfBirth() != null) ? input.dateOfBirth() : customer.getDateOfBirth();
       if (dob.isAfter(LocalDate.now())) {
           throw new BusinessRuleException("Date of birth cannot be in the future.");
       }
       int age = Period.between(dob, LocalDate.now()).getYears();
       // 1. Exclude products already registered by the customer
       Set<Long> ownedProductIds = policyRepository.findByCustomer_CustomerId(customer.getCustomerId())
               .stream()
               .map(p -> p.getProduct().getProductId())
               .collect(Collectors.toSet());
       // 2. Filter active, unowned, age-eligible products
       List<InsuranceProduct> eligibleProducts = productRepository.findByActiveTrue()
               .stream()
               .filter(p -> !ownedProductIds.contains(p.getProductId()))
               .filter(p -> age >= p.getMinEntryAge() && age <= p.getMaxEntryAge())
               .toList();
       if (eligibleProducts.isEmpty()) {
           throw new BusinessRuleException("No eligible insurance products are currently available for you.");
       }
       // 3. Build prompt strictly referencing database products
       String productCatalog = eligibleProducts.stream()
               .map(p -> String.format("- %s (%s): Type=%s, Term=%d months, SumInsured=%s, Premium=%s %s",
                       p.getProductCode(), p.getPolicyName(), p.getPolicyType(),
                       p.getTermMonths(), p.getSumInsured(), p.getPremiumAmount(), p.getPremiumFrequency()))
               .collect(Collectors.joining("\n"));
       String prompt = """
               You are an insurance advisor for HealthDekho.
               Customer Age: %d
               Goals: %s
               Preferred Term: %s
               Preferred Type: %s
               Recommend ONLY from these available products:
               %s
               For each recommended product, respond with one line in this exact format:
               PRODUCT_CODE | SUITABILITY (HIGH or MEDIUM) | Short 1-sentence reason
               """.formatted(
               age,
               Optional.ofNullable(input.insuranceGoals()).orElse("General protection"),
               Optional.ofNullable(input.preferredTerm()).orElse("Any"),
               Optional.ofNullable(input.preferredPolicyType()).orElse("Any"),
               productCatalog
       );
       // 4. Call Spring AI (with graceful fallback if using demo-key)
       Map<String, String[]> aiSuggestions = new LinkedHashMap<>();
       String modelUsed = "gpt-4o-mini";
       try {
           String aiText = chatClient.prompt().user(prompt).call().content();
           if (aiText != null) {
               for (String line : aiText.split("\\R")) {
                   String[] parts = line.split("\\|");
                   if (parts.length >= 3) {
                       String code = parts[0].trim();
                       String suitability = parts[1].trim().toUpperCase();
                       String reason = parts[2].trim();
                       aiSuggestions.put(code, new String[]{suitability, reason});
                   }
               }
           }
       } catch (Exception ex) {
           modelUsed = "spring-ai-fallback";
       }
       // 5. Save AiRecommendationRequest
       AiRecommendationRequest reqEntity = new AiRecommendationRequest();
       reqEntity.setCustomer(customer);
       reqEntity.setInsuranceGoals(input.insuranceGoals());
       reqEntity.setPreferredTerm(input.preferredTerm());
       reqEntity.setPreferredPolicyType(input.preferredPolicyType());
       reqEntity.setCalculatedAge(age);
       reqEntity.setModelName(modelUsed);
       reqEntity.setModelVersion("v1");
       reqEntity.setPromptVersion("rec-v1");
       AiRecommendationRequest savedReq = requestRepository.save(reqEntity);
       // 6. Save AiRecommendationItem rows strictly from eligible DB products
       List<AiRecommendationItemResponse> responseItems = new ArrayList<>();
       int rank = 1;
       for (InsuranceProduct product : eligibleProducts) {
           String[] suggestion = aiSuggestions.get(product.getProductCode());
           String suitability;
           String reason;
           if (suggestion != null) {
               suitability = suggestion[0];
               reason = suggestion[1];
           } else {
               boolean typeMatches = input.preferredPolicyType() != null
&& product.getPolicyType().equalsIgnoreCase(input.preferredPolicyType().trim());
               suitability = typeMatches ? "HIGH" : "MEDIUM";
               reason = typeMatches
                       ? "Directly matches your preferred " + product.getPolicyType() + " insurance category and age profile."
                       : "Eligible " + product.getPolicyType() + " plan offering " + product.getSumInsured() + " coverage.";
           }
           AiRecommendationItem item = new AiRecommendationItem();
           item.setRecommendationRequest(savedReq);
           item.setProduct(product);
           item.setRankOrder(rank);
           item.setRecommendationReason(reason);
           item.setSuitability(suitability);
           item.setSelectedForRegistration(false);
           AiRecommendationItem savedItem = itemRepository.save(item);
           responseItems.add(new AiRecommendationItemResponse(
                   savedItem.getRecommendationItemId(),
                   product.getProductId(),
                   product.getProductCode(),
                   product.getPolicyName(),
                   product.getPolicyType(),
                   product.getTermMonths(),
                   product.getSumInsured(),
                   product.getPremiumFrequency(),
                   product.getPremiumAmount(),
                   savedItem.getRecommendationReason(),
                   savedItem.getSuitability(),
                   savedItem.getRankOrder()
           ));
           rank++;
       }
       return new AiRecommendationResponse(
               savedReq.getRecommendationRequestId(),
               age,
               modelUsed,
               responseItems
       );
   }
}