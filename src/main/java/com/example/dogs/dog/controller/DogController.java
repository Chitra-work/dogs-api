package com.example.dogs.dog.controller;

import com.example.dogs.dog.dto.DogRequest;
import com.example.dogs.dog.dto.DogResponse;
import com.example.dogs.dog.service.DogService;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import io.micronaut.validation.Validated;
import io.micronaut.core.annotation.Nullable;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.UUID;

// Authorisation (not required by the task): add micronaut-security with JWT bearer tokens,
// annotate this controller with @Secured, and use roles such as DOG_READ for GET and
// DOG_ADMIN for POST, PUT and DELETE. The authenticated principal could also be stored
// as "deleted_by" when soft deleting, for the audit trail.
@Controller("/api/dogs/dogs")
@ExecuteOn(TaskExecutors.BLOCKING)
@Validated
public class DogController {

    private final DogService service;

    public DogController(DogService service) {
        this.service = service;
    }

    @Post
    @Status(HttpStatus.CREATED)
    public HttpResponse<DogResponse> create(@Valid @Body DogRequest request) {
        DogResponse created = service.create(request);
        return HttpResponse.created(created)
                .headers(h -> h.location(URI.create("/api/dogs/dogs/" + created.id())));
    }

    @Get("/{id}")
    public DogResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @Get
    public Page<DogResponse> list(
            @Nullable @QueryValue(defaultValue = "") String filter,
            Pageable pageable) {
        return service.list(filter, pageable);
    }

    @Put("/{id}")
    public  DogResponse update(@PathVariable UUID id, @Valid @Body DogRequest request) {
        return service.update(id, request);
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
