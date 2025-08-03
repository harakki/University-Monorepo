package com.harakki.uni.server.software.hw06.dto.response;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * DTO for {@link com.harakki.uni.server.software.hw06.model.Comment}
 */
public record CommentDto(

        Long id,
        String text,
        Long authorId,
        Long postId,
        Timestamp createdAt,
        Timestamp updatedAt

) implements Serializable {
}
