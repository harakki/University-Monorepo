package com.harakki.uni.server.software.hw08.to.hw10.controller;

import com.harakki.uni.server.software.hw08.to.hw10.dto.UserProfileDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.UserSummaryDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.request.UserChangeRequestDto;
import com.harakki.uni.server.software.hw08.to.hw10.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v3/users")
public class UserController {

    public final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<UserSummaryDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/me")
    public UserProfileDto getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return userService.getOrCreateCurrentUser(jwt);
    }

    @PatchMapping("/me")
    public UserSummaryDto updateCurrentUser(@RequestBody @Valid UserChangeRequestDto userChangeRequestDto,
                                            @AuthenticationPrincipal Jwt jwt) {
        return userService.updateCurrentUser(userChangeRequestDto, jwt);
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(#userId, #jwt)")
    public UserSummaryDto updateUser(@PathVariable Long userId,
                                     @RequestBody @Valid UserChangeRequestDto userChangeRequestDto,
                                     @AuthenticationPrincipal Jwt jwt) {
        return userService.updateUser(userId, userChangeRequestDto, jwt);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(#userId, #jwt)")
    public void deleteUser(@PathVariable Long userId,
                           @AuthenticationPrincipal Jwt jwt) {
        userService.deleteUser(userId);
    }

}
