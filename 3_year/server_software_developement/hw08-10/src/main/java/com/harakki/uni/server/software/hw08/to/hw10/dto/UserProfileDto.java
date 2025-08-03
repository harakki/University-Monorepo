package com.harakki.uni.server.software.hw08.to.hw10.dto;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.harakki.uni.server.software.hw08.to.hw10.model.User}
 */
public record UserProfileDto(

        Long id,
        UUID keycloakSubjectId,
        String username,
        String about

) implements Serializable {
}
