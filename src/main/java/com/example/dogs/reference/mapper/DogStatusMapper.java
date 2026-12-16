package com.example.dogs.reference.mapper;

import com.example.dogs.reference.dto.DogStatusDto;
import com.example.dogs.reference.entity.DogStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jsr330")
public interface DogStatusMapper {

    DogStatusDto toDto(DogStatus status);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    DogStatus toEntity(DogStatusDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(DogStatusDto dto, @MappingTarget DogStatus status);
}
