package com.healthdekho.controller;
import com.healthdekho.dto.AiRecommendationRequestDto;
import com.healthdekho.dto.AiRecommendationResponse;
import com.healthdekho.service.AiRecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@RestController
@RequestMapping("/api/recommendations")
public class AiRecommendationController {
   private final AiRecommendationService recommendationService;
   public AiRecommendationController(AiRecommendationService recommendationService) {
       this.recommendationService = recommendationService;
   }
   @PostMapping("/generate")
   public ResponseEntity<AiRecommendationResponse> generate(
           Principal principal,
           @RequestBody AiRecommendationRequestDto request) {
       return ResponseEntity.ok(recommendationService.generateRecommendations(principal.getName(), request));
   }
}