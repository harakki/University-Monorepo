package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.response.CareTipResponseDto;

import java.util.List;
import java.util.UUID;

public interface CareTipService {

    List<CareTipResponseDto> getCareTipsForPet(UUID petId);

}
