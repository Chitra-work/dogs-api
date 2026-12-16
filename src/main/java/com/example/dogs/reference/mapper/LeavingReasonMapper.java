package com.example.dogs.reference.mapper;

import com.example.dogs.reference.dto.LeavingReasonDto;
import com.example.dogs.reference.entity.LeavingReason;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jsr330")
public interface LeavingReasonMapper {

    LeavingReasonDto toDto(LeavingReason reason);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    LeavingReason toEntity(LeavingReasonDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(LeavingReasonDto dto, @MappingTarget LeavingReason reason);
}