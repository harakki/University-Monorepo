package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.request.UserPetCreateRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.response.UserPetResponseDto;

public interface UserPetService {

    UserPetResponseDto createPetForUser(Long userId, UserPetCreateRequestDto dto);

}
