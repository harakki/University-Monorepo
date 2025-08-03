package com.harakki.uni.server.software.hw08.to.hw10.service;

import com.harakki.uni.server.software.hw08.to.hw10.dto.UserProfileDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.UserSummaryDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.mapper.UserMapper;
import com.harakki.uni.server.software.hw08.to.hw10.dto.request.UserChangeRequestDto;
import com.harakki.uni.server.software.hw08.to.hw10.exception.UserNotFoundException;
import com.harakki.uni.server.software.hw08.to.hw10.model.User;
import com.harakki.uni.server.software.hw08.to.hw10.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toSummaryDto)
                .toList();
    }

    public UserProfileDto getOrCreateCurrentUser(Jwt jwt) {
        UUID keycloakId = UUID.fromString(jwt.getSubject());
        String username = jwt.getClaimAsString("preferred_username");
        User user = userRepository.findByKeycloakSubjectId(keycloakId)
                .orElseGet(() -> initLocalUserData(keycloakId));

        return userMapper.toProfileDto(user, username);
    }

    public UserSummaryDto updateCurrentUser(UserChangeRequestDto userChangeRequestDto, Jwt jwt) {
        UUID keycloakId = UUID.fromString(jwt.getSubject());
        User user = userRepository.findByKeycloakSubjectId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + keycloakId + " not found"));
        userMapper.partialUpdate(userChangeRequestDto, user);
        return userMapper.toSummaryDto(userRepository.save(user));
    }

    public UserSummaryDto updateUser(Long userId, UserChangeRequestDto userChangeRequestDto, Jwt jwt) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with local ID " + userId + " not found"));
        userMapper.partialUpdate(userChangeRequestDto, user);
        return userMapper.toSummaryDto(userRepository.save(user));
    }

    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User with local ID " + userId + " not found");
        }
        userRepository.deleteById(userId);
    }

    private User initLocalUserData(UUID keycloakId) {
        User newUser = new User();
        newUser.setKeycloakSubjectId(keycloakId);
        return userRepository.save(newUser);
    }

    public boolean isOwner(Long userId, Jwt jwt) {
        return userRepository.findById(userId)
                .map(User::getKeycloakSubjectId)
                .map(ownerId -> ownerId.equals(UUID.fromString(jwt.getSubject())))
                .orElse(false);
    }

}
