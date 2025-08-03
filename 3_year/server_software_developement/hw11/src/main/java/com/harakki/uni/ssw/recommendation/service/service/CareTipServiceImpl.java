package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.mapper.CareTipMapper;
import com.harakki.uni.ssw.recommendation.service.dto.response.CareTipResponseDto;
import com.harakki.uni.ssw.recommendation.service.exception.NotFoundException;
import com.harakki.uni.ssw.recommendation.service.model.CareTip;
import com.harakki.uni.ssw.recommendation.service.model.Pet;
import com.harakki.uni.ssw.recommendation.service.repository.CareTipRepository;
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
public class CareTipServiceImpl implements CareTipService {

    private final PetRepository petRepository;
    private final CareTipRepository careTipRepository;
    private final CareTipMapper careTipMapper;

    @Override
    public List<CareTipResponseDto> getCareTipsForPet(UUID petId) {
        log.debug("Fetching care tips recommendations for petId: {}", petId);

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new NotFoundException("Pet with id " + petId + " not found"));

        Integer ageInMonths = calculateAgeInMonths(pet.getBirthDate());
        log.debug("Calculated age in months for pet {}: {}", petId, ageInMonths);
        if (ageInMonths == null) {
            log.warn("Pet {} has no birth date, applying recommendations for 'adult' (using high age value)", petId);
            ageInMonths = Integer.MAX_VALUE / 12;
        }

        List<CareTip> tips = careTipRepository.findRecommendationsForPet(petId, ageInMonths);
        log.info("Found {} care tips for pet {}", tips.size(), petId);

        return tips.stream()
                .map(careTipMapper::toResponseDto)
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
