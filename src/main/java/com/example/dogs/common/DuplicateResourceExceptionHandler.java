package com.example.dogs.common;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;

@Produces
@Singleton
public class DuplicateResourceExceptionHandler
        implements ExceptionHandler<DuplicateResourceException, HttpResponse<ApiError>> {

    @Override
    public HttpResponse<ApiError> handle(HttpRequest request, DuplicateResourceException e) {
        return HttpResponse.status(HttpStatus.CONFLICT)
                .body(new ApiError(409, "Conflict", e.getMessage()));
    }
}
