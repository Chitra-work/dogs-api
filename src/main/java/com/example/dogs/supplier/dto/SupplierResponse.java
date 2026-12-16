package com.example.dogs.supplier.dto;

import io.micronaut.serde.annotation.Serdeable;
import java.util.UUID;

@Serdeable
public record SupplierResponse(UUID id, String name) {}