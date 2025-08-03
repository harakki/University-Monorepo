package com.harakki.uni.ssw.recommendation.service.dto.request;

import com.harakki.uni.ssw.recommendation.service.model.ReminderStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalDate;

public record ReminderUpdateRequestDto(

        @Size(min = 1, max = 50)
        String type,

        @Size(max = 255)
        String description,

        @FutureOrPresent
        LocalDate dueDate,

        ReminderStatus status

) implements Serializable {
}
