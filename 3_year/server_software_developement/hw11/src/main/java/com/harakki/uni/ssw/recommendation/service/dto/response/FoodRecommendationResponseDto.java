package com.harakki.uni.ssw.recommendation.service.dto.response;

import com.harakki.uni.ssw.recommendation.service.model.Food;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link Food}
 */
public record FoodRecommendationResponseDto(

        UUID foodId,
        String name,
        String brand,
        String description

) implements Serializable {
}
