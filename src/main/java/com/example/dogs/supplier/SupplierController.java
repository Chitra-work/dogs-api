package com.example.dogs.supplier;

import io.micronaut.data.model.Page;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.validation.Valid;

import io.micronaut.data.model.Pageable;
import java.net.URI;
import java.util.UUID;

@Controller("/api/dogs/suppliers")
@ExecuteOn(TaskExecutors.BLOCKING)
public class SupplierController {

    private final SupplierService service;

    public SupplierController(SupplierService service) {
        this.service = service;
    }

    @Post
    public HttpResponse<SupplierDto> create(@Valid @Body SupplierDto dto) {
        SupplierDto created = service.create(dto);
        return HttpResponse.created(created)
                .headers(h -> h.location(URI.create("/api/dogs/suppliers/" + created.id())));
    }

    @Get
    public Page<SupplierDto> list(Pageable pageable) {
        return service.list(pageable);
    }

   @Get("/{id}")
   public SupplierDto get(@PathVariable UUID id) {
        return service.get(id);
   }

   @Put("/{id}")
   public SupplierDto update(@PathVariable UUID id, @Valid @Body SupplierDto dto) {
        return service.update(id, dto);
   }

   @Delete("/{id}")
   @Status(HttpStatus.NO_CONTENT)
   public void delete(@PathVariable UUID id) {
        service.delete(id);
   }
}
