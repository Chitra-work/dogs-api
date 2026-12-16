package com.example.dogs.supplier.controller;

import com.example.dogs.supplier.dto.SupplierRequest;
import com.example.dogs.supplier.dto.SupplierResponse;
import com.example.dogs.supplier.service.SupplierService;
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
    @Status(HttpStatus.CREATED)
    public HttpResponse<SupplierResponse> create(@Valid @Body SupplierRequest request) {
        SupplierResponse created = service.create(request);
        return HttpResponse.created(created)
                .headers(h -> h.location(URI.create("/api/dogs/suppliers/" + created.id())));
    }

    @Get
    public Page<SupplierResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

   @Get("/{id}")
   public SupplierResponse get(@PathVariable UUID id) {
        return service.get(id);
   }

   @Put("/{id}")
   public SupplierResponse update(@PathVariable UUID id,
                                  @Valid @Body SupplierRequest request) {
        return service.update(id, request);
   }

   @Delete("/{id}")
   @Status(HttpStatus.NO_CONTENT)
   public void delete(@PathVariable UUID id) {
        service.delete(id);
   }
}
