package com.example.dogs.common;

import io.micronaut.http.server.exceptions.ExceptionHandler;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Produces;
import jakarta.inject.Singleton;

@Produces
@Singleton
public class InvalidRequestExceptionHandler
        implements ExceptionHandler<InvalidRequestException, HttpResponse<ApiError>> {

    @Override
    public HttpResponse<ApiError> handle(HttpRequest request, InvalidRequestException e) {
        return HttpResponse.badRequest(new ApiError(400, "Bad Request", e.getMessage()));
    }
}
