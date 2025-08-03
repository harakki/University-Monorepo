package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.mapper.FoodMapper;
import com.harakki.uni.ssw.recommendation.service.dto.response.FoodRecommendationResponseDto;
import com.harakki.uni.ssw.recommendation.service.exception.NotFoundException;
import com.harakki.uni.ssw.recommendation.service.model.Food;
import com.harakki.uni.ssw.recommendation.service.model.Pet;
import com.harakki.uni.ssw.recommendation.service.repository.FoodRepository;
import com.harakki.uni.ssw.recommendation.service.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FoodRecommendationServiceImpl implements FoodRecommendationService {

    private final PetRepository petRepository;
    private final FoodRepository foodRepository;
    private final FoodMapper foodMapper;

    @Override
    public List<FoodRecommendationResponseDto> getFoodRecommendationsForPet(UUID petId) {
        log.debug("Fetching food recommendations for petId: {}", petId);

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new NotFoundException("Pet with id " + petId + " not found"));

        Integer ageInMonths = calculateAgeInMonths(pet.getBirthDate());
        log.debug("Calculated age in months for pet {}: {}", petId, ageInMonths);
        if (ageInMonths == null) {
            log.warn("Pet {} has no birth date, applying recommendations for 'adult' (using high age value)", petId);
            ageInMonths = Integer.MAX_VALUE / 12;
        }

        List<Food> recommendations = foodRepository.findRecommendationsForPet(petId, ageInMonths);
        log.info("Found {} food recommendations for pet {}", recommendations.size(), petId);

        return recommendations.stream()
                .map(foodMapper::toRecommendationResponseDto)
                .collect(Collectors.toList());
    }

    private Integer calculateAgeInMonths(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return Period.between(birthDate, LocalDate.now()).getYears() * 12 +
                Period.between(birthDate, LocalDate.now()).getMonths();
    }

}
