package com.example.dogs.supplier.service;

import com.example.dogs.supplier.dto.SupplierRequest;
import com.example.dogs.supplier.dto.SupplierResponse;
import com.example.dogs.supplier.entity.Supplier;
import com.example.dogs.supplier.mapper.SupplierMapper;
import com.example.dogs.supplier.repository.SupplierRepository;
import com.example.dogs.common.ResourceNotFoundException;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Sort;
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

    @Transactional(readOnly = true)
    public Page<SupplierResponse> list(Pageable pageable) {
        Pageable stablePageable = stablePageable(pageable);
        return repository.findByDeletedAtIsNull(stablePageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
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

    private Pageable stablePageable(Pageable pageable) {
        return pageable.getSort().isSorted() ? pageable
                : Pageable.from(pageable.getNumber(), pageable.getSize(),
                        Sort.of(Sort.Order.asc("name"), Sort.Order.asc("id")));
    }
}
