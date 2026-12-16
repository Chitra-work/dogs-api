package com.example.dogs.dog.dto;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;

import java.time.LocalDate;
import java.util.UUID;

@Serdeable
public record DogResponse(
        UUID id,
        String name,
        String breed,
        UUID supplierId,
        String supplierName,
        String badgeId,
        String gender,
        LocalDate birthDate,
        LocalDate dateAcquired,
        UUID statusId,
        String statusName,
        @Nullable LocalDate leavingDate,
        @Nullable UUID leavingReasonId,
        @Nullable String leavingReasonName,
        @Nullable UUID kennellingCharacteristicId,
        @Nullable String kennellingCharacteristic) {
}
