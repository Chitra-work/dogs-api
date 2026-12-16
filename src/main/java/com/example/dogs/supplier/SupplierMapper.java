package com.example.dogs.supplier;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.control.MappingControl;

@Mapper(componentModel = "jsr330")
public interface SupplierMapper {

    SupplierDto toDto(Supplier supplier);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Supplier toEntity(SupplierDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(SupplierDto dto, @MappingTarget Supplier supplier);

}
