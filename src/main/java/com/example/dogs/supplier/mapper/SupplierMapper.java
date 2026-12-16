package com.example.dogs.supplier.mapper;

import com.example.dogs.supplier.dto.SupplierRequest;
import com.example.dogs.supplier.dto.SupplierResponse;
import com.example.dogs.supplier.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jsr330")
public interface SupplierMapper {

    SupplierResponse toResponse(Supplier supplier);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Supplier toEntity(SupplierRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(SupplierRequest request, @MappingTarget Supplier supplier);

}
