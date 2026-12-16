package com.example.dogs.common;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record ApiError(int status, String error, String message) {

}
