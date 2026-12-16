package com.example.dogs.supplier;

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
    public SupplierDto create(SupplierDto dto) {
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Transactional
    public Page<SupplierDto> list(Pageable pageable) {
        return repository.findByDeletedAtIsNull(pageable).map(mapper::toDto);
    }

    @Transactional
    public SupplierDto get(UUID id) {
        return mapper.toDto(find(id));
    }

    @Transactional
    public SupplierDto update(UUID id, SupplierDto dto) {
        Supplier supplier = find(id);
        mapper.updateEntity(dto, supplier);
        return mapper.toDto(repository.update(supplier));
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
