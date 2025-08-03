package com.harakki.uni.ssw.recommendation.service.dto.response;

import java.io.Serializable;
import java.util.UUID;

public record CareTipResponseDto(

        UUID tipId,
        String title,
        String content,
        String category

) implements Serializable {
}
