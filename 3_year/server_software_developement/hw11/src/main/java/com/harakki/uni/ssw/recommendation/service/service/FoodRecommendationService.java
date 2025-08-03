package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.response.FoodRecommendationResponseDto;

import java.util.List;
import java.util.UUID;

public interface FoodRecommendationService {

    List<FoodRecommendationResponseDto> getFoodRecommendationsForPet(UUID petId);

}
