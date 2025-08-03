package com.harakki.uni.ssw.recommendation.service.dto.mapper;

import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderCreationRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.request.ReminderUpdateRequestDto;
import com.harakki.uni.ssw.recommendation.service.dto.response.ReminderResponseDto;
import com.harakki.uni.ssw.recommendation.service.model.Pet;
import com.harakki.uni.ssw.recommendation.service.model.Reminder;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReminderMapper {

    @Mapping(source = "pet.petId", target = "petId")
    @Mapping(source = "pet.name", target = "petName")
    ReminderResponseDto toReminderResponseDto(Reminder reminder);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "pet", ignore = true)
    Reminder toReminder(ReminderCreationRequestDto reminderCreationRequestDto, Pet pet);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pet", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(ReminderUpdateRequestDto reminderUpdateRequestDto, @MappingTarget Reminder reminder);

}
