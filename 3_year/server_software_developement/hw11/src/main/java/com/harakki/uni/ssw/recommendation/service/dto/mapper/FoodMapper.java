package com.harakki.uni.ssw.recommendation.service.dto.mapper;

import com.harakki.uni.ssw.recommendation.service.dto.response.FoodRecommendationResponseDto;
import com.harakki.uni.ssw.recommendation.service.model.Food;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FoodMapper {

    FoodRecommendationResponseDto toRecommendationResponseDto(Food food);

}
