package com.harakki.uni.server.software.hw08.to.hw10.dto.response;

import java.io.Serializable;
import java.time.Instant;

/**
 * DTO for ErrorResponse
 */
public record ErrorResponseDto(

        Instant timestamp,
        int status,
        String error,
        String message,
        String path

) implements Serializable {
}
