package com.harakki.uni.ssw.recommendation.service.controller;

import com.harakki.uni.ssw.recommendation.service.dto.request.UserPetCreateRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.response.UserPetResponseDto;
import com.harakki.uni.ssw.recommendation.service.service.UserPetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/users/{userId}/pets")
@RequiredArgsConstructor
public class UserPetController {

    private final UserPetService userPetService;

    @PostMapping
    public ResponseEntity<UserPetResponseDto> createPet(@PathVariable Long userId,
                                                        @Valid @RequestBody UserPetCreateRequestDto requestDto) {
        UserPetResponseDto createdPet = userPetService.createPetForUser(userId, requestDto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{petId}")
                .buildAndExpand(createdPet.petId())
                .toUri();

        return ResponseEntity.created(location).body(createdPet);
    }

}
