package com.example.dogs.supplier;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Serdeable
public record SupplierDto(UUID id,  @NotBlank @Size(max = 255) String name ){

}
