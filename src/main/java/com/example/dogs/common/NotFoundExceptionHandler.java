package com.example.dogs.common;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;

@Produces
@Singleton
public class NotFoundExceptionHandler
        implements ExceptionHandler<ResourceNotFoundException, HttpResponse<ApiError>> {

    @Override
    public HttpResponse<ApiError> handle(HttpRequest request, ResourceNotFoundException e) {
        return HttpResponse.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(404, "Not Found", e.getMessage()));
    }
}
