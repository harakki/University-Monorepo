package com.harakki.uni.ssw.recommendation.service.dto.response;

import com.harakki.uni.ssw.recommendation.service.model.ReminderStatus;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public record ReminderResponseDto(

        Long id,
        UUID petId,
        String petName,
        LocalDate dueDate,
        String type,
        String description,
        ReminderStatus status

) implements Serializable {
}
