package com.harakki.uni.ssw.recommendation.service.service;

import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderCreationRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderUpdateRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.response.ReminderResponseDto;
import com.harakki.uni.ssw.recommendation.service.model.ReminderStatus;

import java.util.List;

public interface ReminderService {

    List<ReminderResponseDto> getRemindersForUser(Long userId, ReminderStatus status);

    ReminderResponseDto getReminderById(Long userId, Long reminderId);

    ReminderResponseDto createReminder(Long userId, ReminderCreationRequestDto request);

    ReminderResponseDto updateReminder(Long userId, Long reminderId, ReminderUpdateRequestDto updateRequest);

    void deleteReminder(Long userId, Long reminderId);

}
