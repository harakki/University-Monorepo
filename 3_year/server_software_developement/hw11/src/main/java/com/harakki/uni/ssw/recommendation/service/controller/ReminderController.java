package com.harakki.uni.ssw.recommendation.service.controller;

import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderCreationRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderUpdateRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.response.ReminderResponseDto;
import com.harakki.uni.ssw.recommendation.service.model.ReminderStatus;
import com.harakki.uni.ssw.recommendation.service.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users/{userId}/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    public ResponseEntity<List<ReminderResponseDto>> getReminders(@PathVariable Long userId,
                                                                  @RequestParam(required = false) ReminderStatus status) {
        return ResponseEntity.ok(reminderService.getRemindersForUser(userId, status));
    }

    @PostMapping
    public ResponseEntity<ReminderResponseDto> createReminder(@PathVariable Long userId,
                                                              @Valid @RequestBody ReminderCreationRequestDto requestDto) {
        var createdReminder = reminderService.createReminder(userId, requestDto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{reminderId}")
                .buildAndExpand(userId, createdReminder.id())
                .toUri();

        return ResponseEntity.created(location).body(createdReminder);
    }

    @GetMapping("/{reminderId}")
    public ResponseEntity<ReminderResponseDto> getReminder(@PathVariable Long userId, @PathVariable Long reminderId) {
        return ResponseEntity.ok(reminderService.getReminderById(userId, reminderId));
    }

    @PatchMapping("/{reminderId}")
    public ResponseEntity<ReminderResponseDto> updateReminder(@PathVariable Long userId,
                                                              @PathVariable Long reminderId,
                                                              @Valid @RequestBody ReminderUpdateRequestDto requestDto) {
        var updatedReminder = reminderService.updateReminder(userId, reminderId, requestDto);
        return ResponseEntity.ok().body(updatedReminder);
    }

    @DeleteMapping("/{reminderId}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long userId, @PathVariable Long reminderId) {
        reminderService.deleteReminder(userId, reminderId);
        return ResponseEntity.noContent().build();
    }

}
