package com.harakki.uni.ssw.recommendation.service.dto.mapper;

import com.harakki.uni.ssw.recommendation.service.dto.response.CareTipResponseDto;
import com.harakki.uni.ssw.recommendation.service.model.CareTip;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CareTipMapper {

    CareTipResponseDto toResponseDto(CareTip careTip);

}
