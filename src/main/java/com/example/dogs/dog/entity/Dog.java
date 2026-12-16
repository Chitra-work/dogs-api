package com.example.dogs.dog.entity;

import io.micronaut.data.annotation.AutoPopulated;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.data.annotation.MappedProperty;
import io.micronaut.core.annotation.Nullable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@MappedEntity("dog")
public class Dog {

    @Id
    @AutoPopulated
    private UUID id;

    private String name;
    private String breed;
    private UUID supplierId;
    private String badgeId;
    private String gender;
    private LocalDate birthDate;
    private LocalDate dateAcquired;
    private UUID statusId;

    @Nullable
    private LocalDate leavingDate;

    @Nullable
    private UUID leavingReasonId;

    @Nullable
    @MappedProperty("kennelling_characteristic")
    private UUID kennellingCharacteristicId;

    @Nullable
    private Instant deletedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(UUID supplierId) {
        this.supplierId = supplierId;
    }

    public String getBadgeId() {
        return badgeId;
    }

    public void setBadgeId(String badgeId) {
        this.badgeId = badgeId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public LocalDate getDateAcquired() {
        return dateAcquired;
    }

    public void setDateAcquired(LocalDate dateAcquired) {
        this.dateAcquired = dateAcquired;
    }

    public UUID getStatusId() {
        return statusId;
    }

    public void setStatusId(UUID statusId) {
        this.statusId = statusId;
    }

    @Nullable
    public LocalDate getLeavingDate() {
        return leavingDate;
    }

    public void setLeavingDate(@Nullable LocalDate leavingDate) {
        this.leavingDate = leavingDate;
    }

    @Nullable
    public UUID getLeavingReasonId() {
        return leavingReasonId;
    }

    public void setLeavingReasonId(@Nullable UUID leavingReasonId) {
        this.leavingReasonId = leavingReasonId;
    }

    @Nullable
    public UUID getKennellingCharacteristicId() {
        return kennellingCharacteristicId;
    }

    public void setKennellingCharacteristicId(@Nullable UUID kennellingCharacteristicId) {
        this.kennellingCharacteristicId = kennellingCharacteristicId;
    }

    @Nullable
    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(@Nullable Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
}
