package com.example.dogs.reference.controller;

import com.example.dogs.reference.dto.LeavingReasonDto;
import com.example.dogs.reference.service.LeavingReasonService;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.UUID;

@Controller("/api/dogs/leaving-reasons")
@ExecuteOn(TaskExecutors.BLOCKING)
public class LeavingReasonController {

    private final LeavingReasonService service;

    public LeavingReasonController(LeavingReasonService service) {
        this.service = service;
    }

    @Post
    @Status(HttpStatus.CREATED)
    public HttpResponse<LeavingReasonDto> create(
            @Valid @Body LeavingReasonDto dto) {
        LeavingReasonDto created = service.create(dto);
        return HttpResponse.created(created)
                .headers(h -> h.location(
                        URI.create("/api/dogs/leaving-reasons/" + created.id())));
    }

    @Get
    public Page<LeavingReasonDto> list(Pageable pageable) {
        return service.list(pageable);
    }

    @Get("/{id}")
    public LeavingReasonDto get(@PathVariable UUID id) {
        return service.get(id);
    }

    @Put("/{id}")
    public LeavingReasonDto update(@PathVariable UUID id,
                                   @Valid @Body LeavingReasonDto dto) {
        return service.update(id, dto);
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}