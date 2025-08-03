package com.harakki.uni.server.software.hw06.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link com.harakki.uni.server.software.hw06.model.Comment}
 */
public record UpdateCommentRequest(

        @Size(max = 1020)
        @NotBlank(message = "Text should not be empty")
        String text

) implements Serializable {
}
