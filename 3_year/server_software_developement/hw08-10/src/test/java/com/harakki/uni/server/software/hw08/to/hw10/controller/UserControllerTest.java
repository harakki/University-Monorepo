package com.harakki.uni.server.software.hw08.to.hw10.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harakki.uni.server.software.hw08.to.hw10.dto.request.UserChangeRequestDto;
import com.harakki.uni.server.software.hw08.to.hw10.model.User;
import com.harakki.uni.server.software.hw08.to.hw10.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class UserControllerTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:latest"));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID userKeycloakId;
    private UUID adminKeycloakId;
    private User testUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        userKeycloakId = UUID.randomUUID();
        adminKeycloakId = UUID.randomUUID();

        testUser = new User();
        testUser.setKeycloakSubjectId(userKeycloakId);
        testUser.setAbout("Regular User");
        testUser = userRepository.saveAndFlush(testUser);

        adminUser = new User();
        adminUser.setKeycloakSubjectId(adminKeycloakId);
        adminUser.setAbout("Admin User");
        adminUser = userRepository.saveAndFlush(adminUser);
    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtAuth(UUID subjectId, String username, String roles) {
        List<SimpleGrantedAuthority> authoritiesList = Stream.of(roles)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .toList();

        GrantedAuthority[] authoritiesArray = authoritiesList.toArray(new GrantedAuthority[0]);

        return SecurityMockMvcRequestPostProcessors.jwt()
                .authorities(authoritiesArray)
                .jwt(token -> token
                        .subject(subjectId.toString())
                        .claim("preferred_username", username)
                        .claim("realm_access", Map.of("roles", List.of(roles)))
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(300))
                );
    }


    // GET /api/v3/users

    @Test
    void getAllUsers_asUser_shouldReturnUserSummaryList() throws Exception {
        mockMvc.perform(get("/api/v3/users")
                        .with(jwtAuth(userKeycloakId, "testuser", "USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(testUser.getId().intValue()))
                .andExpect(jsonPath("$[0].keycloakSubjectId").value(userKeycloakId.toString()))
                .andExpect(jsonPath("$[0].about").value("Regular User"))
                .andExpect(jsonPath("$[0].username").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(adminUser.getId().intValue()))
                .andExpect(jsonPath("$[1].keycloakSubjectId").value(adminKeycloakId.toString()))
                .andExpect(jsonPath("$[1].username").doesNotExist());
    }

    @Test
    void getAllUsers_asAdmin_shouldReturnUserSummaryList() throws Exception {
        mockMvc.perform(get("/api/v3/users")
                        .with(jwtAuth(adminKeycloakId, "adminuser", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].username").doesNotExist());
    }

    @Test
    void getAllUsers_asAnonymous_shouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v3/users"))
                .andExpect(status().isUnauthorized());
    }

    // GET /api/v3/users/me

    @Test
    void getCurrentUser_existingUser_shouldReturnUserProfileDto() throws Exception {
        String jwtUsername = "testuser-from-jwt";
        mockMvc.perform(get("/api/v3/users/me")
                        .with(jwtAuth(userKeycloakId, jwtUsername, "USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(testUser.getId().intValue()))
                .andExpect(jsonPath("$.keycloakSubjectId").value(userKeycloakId.toString()))
                .andExpect(jsonPath("$.about").value("Regular User"))
                .andExpect(jsonPath("$.username").value(jwtUsername));
    }

    @Test
    void getCurrentUser_newUser_shouldCreateAndReturnUserProfileDto() throws Exception {
        UUID newUserId = UUID.randomUUID();
        String newUsername = "newbie";

        assertThat(userRepository.findByKeycloakSubjectId(newUserId)).isEmpty();

        mockMvc.perform(get("/api/v3/users/me")
                        .with(jwtAuth(newUserId, newUsername, "USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.keycloakSubjectId").value(newUserId.toString()))
                .andExpect(jsonPath("$.about").value(nullValue()))
                .andExpect(jsonPath("$.username").value(newUsername));

        assertThat(userRepository.findByKeycloakSubjectId(newUserId)).isPresent();
    }

    @Test
    void getCurrentUser_asAnonymous_shouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v3/users/me"))
                .andExpect(status().isUnauthorized());
    }

    // PATCH /api/v3/users/{userId}

    @Test
    void updateUser_asAdmin_updatingOther_shouldSucceed() throws Exception {
        UserChangeRequestDto updateDto = new UserChangeRequestDto("Updated by Admin");

        mockMvc.perform(patch("/api/v3/users/{userId}", testUser.getId())
                        .with(jwtAuth(adminKeycloakId, "admin", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(testUser.getId().intValue()))
                .andExpect(jsonPath("$.keycloakSubjectId").value(userKeycloakId.toString()))
                .andExpect(jsonPath("$.about").value("Updated by Admin"))
                .andExpect(jsonPath("$.username").doesNotExist());

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getAbout()).isEqualTo("Updated by Admin");
    }

    @Test
    void updateUser_asUser_updatingSelf_shouldSucceed() throws Exception {
        UserChangeRequestDto updateDto = new UserChangeRequestDto("Updated by Myself");

        mockMvc.perform(patch("/api/v3/users/{userId}", testUser.getId())
                        .with(jwtAuth(userKeycloakId, "testuser", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.about").value("Updated by Myself"))
                .andExpect(jsonPath("$.username").doesNotExist());

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(updatedUser.getAbout()).isEqualTo("Updated by Myself");
    }

    @Test
    void updateUser_asUser_updatingOther_shouldReturnForbidden() throws Exception {
        UserChangeRequestDto updateDto = new UserChangeRequestDto("Trying to update");

        mockMvc.perform(patch("/api/v3/users/{userId}", adminUser.getId())
                        .with(jwtAuth(userKeycloakId, "testuser", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access Denied"))
                .andExpect(jsonPath("$.path").value("/api/v3/users/" + adminUser.getId()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void updateUser_withInvalidData_shouldReturnBadRequest() throws Exception {
        String longAbout = "a".repeat(130);
        UserChangeRequestDto invalidDto = new UserChangeRequestDto(longAbout);

        mockMvc.perform(patch("/api/v3/users/{userId}", testUser.getId())
                        .with(jwtAuth(userKeycloakId, "testuser", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Validation failed")))
                .andExpect(jsonPath("$.message", containsString("about: size must be between 0 and 128")))
                .andExpect(jsonPath("$.path").value("/api/v3/users/" + testUser.getId()));
    }

    @Test
    void updateUser_nonExistentUser_shouldReturnNotFound() throws Exception {
        UserChangeRequestDto updateDto = new UserChangeRequestDto("Update");
        long nonExistentId = 9999L;

        mockMvc.perform(patch("/api/v3/users/{userId}", nonExistentId)
                        .with(jwtAuth(adminKeycloakId, "admin", "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User with local ID " + nonExistentId + " not found"))
                .andExpect(jsonPath("$.path").value("/api/v3/users/" + nonExistentId));
    }

    @Test
    void updateUser_asAnonymous_shouldReturnUnauthorized() throws Exception {
        UserChangeRequestDto updateDto = new UserChangeRequestDto("Update");
        mockMvc.perform(patch("/api/v3/users/{userId}", testUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isUnauthorized());
    }

    // DELETE /api/v3/users/{userId}

    @Test
    void deleteUser_asAdmin_deletingOther_shouldSucceed() throws Exception {
        assertThat(userRepository.findById(testUser.getId())).isPresent();

        mockMvc.perform(delete("/api/v3/users/{userId}", testUser.getId())
                        .with(jwtAuth(adminKeycloakId, "admin", "ADMIN")))
                .andExpect(status().isOk());

        assertThat(userRepository.findById(testUser.getId())).isEmpty();
    }

    @Test
    void deleteUser_asUser_deletingSelf_shouldSucceed() throws Exception {
        assertThat(userRepository.findById(testUser.getId())).isPresent();

        mockMvc.perform(delete("/api/v3/users/{userId}", testUser.getId())
                        .with(jwtAuth(userKeycloakId, "testuser", "USER")))
                .andExpect(status().isOk());

        assertThat(userRepository.findById(testUser.getId())).isEmpty();
    }

    @Test
    void deleteUser_asUser_deletingOther_shouldReturnForbidden() throws Exception {
        mockMvc.perform(delete("/api/v3/users/{userId}", adminUser.getId())
                        .with(jwtAuth(userKeycloakId, "testuser", "USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void deleteUser_nonExistentUser_shouldReturnNotFound() throws Exception {
        long nonExistentId = 9999L;
        mockMvc.perform(delete("/api/v3/users/{userId}", nonExistentId)
                        .with(jwtAuth(adminKeycloakId, "admin", "ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User with local ID " + nonExistentId + " not found"));
    }

    @Test
    @DisplayName("DELETE /{userId} - Fail as Anonymous - Should return 401 Unauthorized")
    void deleteUser_asAnonymous_shouldReturnUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/v3/users/{userId}", testUser.getId()))
                .andExpect(status().isUnauthorized());
    }

}
