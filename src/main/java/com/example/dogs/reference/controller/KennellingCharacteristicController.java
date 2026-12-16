package com.example.dogs.reference.controller;

import com.example.dogs.reference.dto.KennellingCharacteristicDto;
import com.example.dogs.reference.service.KennellingCharacteristicService;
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

@Controller("/api/dogs/kennelling-characteristics")
@ExecuteOn(TaskExecutors.BLOCKING)
public class KennellingCharacteristicController {

    private final KennellingCharacteristicService service;

    public KennellingCharacteristicController(
            KennellingCharacteristicService service) {
        this.service = service;
    }

    @Post
    @Status(HttpStatus.CREATED)
    public HttpResponse<KennellingCharacteristicDto> create(
            @Valid @Body KennellingCharacteristicDto dto) {
        KennellingCharacteristicDto created = service.create(dto);
        return HttpResponse.created(created)
                .headers(h -> h.location(URI.create(
                        "/api/dogs/kennelling-characteristics/" + created.id())));
    }

    @Get
    public Page<KennellingCharacteristicDto> list(Pageable pageable) {
        return service.list(pageable);
    }

    @Get("/{id}")
    public KennellingCharacteristicDto get(@PathVariable UUID id) {
        return service.get(id);
    }

    @Put("/{id}")
    public KennellingCharacteristicDto update(
            @PathVariable UUID id,
            @Valid @Body KennellingCharacteristicDto dto) {
        return service.update(id, dto);
    }

    @Delete("/{id}")
    @Status(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}