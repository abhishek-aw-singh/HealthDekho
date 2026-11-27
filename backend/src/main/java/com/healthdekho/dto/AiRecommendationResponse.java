package com.healthdekho.dto;
import java.util.List;
public record AiRecommendationResponse(
   Long recommendationRequestId,
   Integer calculatedAge,
   String modelName,
   List<AiRecommendationItemResponse> recommendations
) {}