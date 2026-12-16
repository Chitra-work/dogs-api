package com.example.dogs.supplier.service;

import com.example.dogs.supplier.dto.SupplierRequest;
import com.example.dogs.supplier.dto.SupplierResponse;
import com.example.dogs.supplier.entity.Supplier;
import com.example.dogs.supplier.mapper.SupplierMapper;
import com.example.dogs.supplier.repository.SupplierRepository;
import com.example.dogs.common.ResourceNotFoundException;
import io.micronaut.data.model.Page;
import jakarta.inject.Singleton;
import io.micronaut.transaction.annotation.Transactional;

import io.micronaut.data.model.Pageable;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class SupplierService {

    private final SupplierRepository repository;
    private final SupplierMapper mapper;

    public SupplierService(SupplierRepository repository, SupplierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public Page<SupplierResponse> list(Pageable pageable) {
        return repository.findByDeletedAtIsNull(pageable).map(mapper::toResponse);
    }

    @Transactional
    public SupplierResponse get(UUID id) {
        return mapper.toResponse(find(id));
    }

    @Transactional
    public SupplierResponse update(UUID id, SupplierRequest request) {
        Supplier supplier = find(id);
        mapper.updateEntity(request, supplier);
        return mapper.toResponse(repository.update(supplier));
    }

    @Transactional
    public void delete(UUID id) {
        Supplier supplier = find(id);
        supplier.setDeletedAt(Instant.now());
        repository.update(supplier);
    }


    private Supplier find(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " +id));
    }
}
