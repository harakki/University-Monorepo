package com.harakki.uni.server.software.hw08.to.hw10.dto.request;

import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link com.harakki.uni.server.software.hw08.to.hw10.model.User}
 */
public record UserChangeRequestDto(

        @Size(max = 128)
        String about

) implements Serializable {
}
