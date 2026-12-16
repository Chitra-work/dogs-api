package com.example.dogs.reference.dto;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

@Serdeable
public record KennellingCharacteristicDto(
        UUID id,
        @NotBlank @Size(max = 255) String description
) {}