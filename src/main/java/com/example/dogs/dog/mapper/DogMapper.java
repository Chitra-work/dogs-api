package com.example.dogs.dog.mapper;

import com.example.dogs.dog.dto.DogRequest;
import com.example.dogs.dog.dto.DogResponse;
import com.example.dogs.dog.entity.Dog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jsr330")
public interface DogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Dog toEntity(DogRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(DogRequest request, @MappingTarget Dog dog);

    DogResponse toResponse(Dog dog,
                           String supplierName,
                           String statusName,
                           String leavingReasonName,
                           String kennellingCharacteristic);

}

