package com.harakki.uni.server.software.hw08.to.hw10.dto.mapper;

import com.harakki.uni.server.software.hw08.to.hw10.dto.UserProfileDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.UserSummaryDto;
import com.harakki.uni.server.software.hw08.to.hw10.dto.request.UserChangeRequestDto;
import com.harakki.uni.server.software.hw08.to.hw10.model.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserSummaryDto toSummaryDto(User user);

    UserProfileDto toProfileDto(User user, String username);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(UserChangeRequestDto userChangeRequestDto, @MappingTarget User user);

}
