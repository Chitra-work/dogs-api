package com.example.dogs.supplier.dto;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Serdeable
public record SupplierRequest(
        @NotBlank @Size(max = 255) String name
) {}