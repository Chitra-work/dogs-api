package com.example.dogs.dog.dto;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

@Serdeable
public record DogRequest (
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Size(max = 255) String breed,
    @NotNull UUID supplierId,
    @NotBlank @Size(max = 50) String badgeId,
    @NotBlank @Size(max = 20) String gender,
    @NotNull @PastOrPresent LocalDate birthDate,
    @NotNull LocalDate dateAcquired,
    @NotNull UUID statusId,
    @Nullable LocalDate leavingDate,
    @Nullable UUID leavingReasonId,
    @Nullable UUID kennellingCharacteristicId) {

}
