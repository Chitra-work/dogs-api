package com.example.dogs.reference.mapper;

import com.example.dogs.reference.dto.KennellingCharacteristicDto;
import com.example.dogs.reference.entity.KennellingCharacteristic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jsr330")
public interface KennellingCharacteristicMapper {

    KennellingCharacteristicDto toDto(KennellingCharacteristic characteristic);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    KennellingCharacteristic toEntity(KennellingCharacteristicDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(KennellingCharacteristicDto dto,
                      @MappingTarget KennellingCharacteristic characteristic);
}