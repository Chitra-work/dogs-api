package com.example.dogs.reference.service;

import com.example.dogs.reference.dto.DogStatusDto;
import com.example.dogs.reference.entity.DogStatus;
import com.example.dogs.reference.mapper.DogStatusMapper;
import com.example.dogs.reference.repository.DogStatusRepository;
import com.example.dogs.common.DuplicateResourceException;
import com.example.dogs.common.ResourceNotFoundException;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Sort;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class DogStatusService {

    private final DogStatusRepository repository;
    private final DogStatusMapper mapper;

    public DogStatusService(DogStatusRepository repository, DogStatusMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public DogStatusDto create(DogStatusDto dto) {
        if (repository.existsByName(dto.name())) {
            throw new DuplicateResourceException("Dog status already exists: " + dto.name());
        }
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public Page<DogStatusDto> list(Pageable pageable) {
        Pageable stablePageable = stablePageable(pageable);
        return repository.findByDeletedAtIsNull(stablePageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public DogStatusDto get(UUID id) {
        return mapper.toDto(find(id));
    }

    @Transactional
    public DogStatusDto update(UUID id, DogStatusDto dto) {
        DogStatus status = find(id);
        repository.findByName(dto.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Dog status already exists: " + dto.name());
                });
        mapper.updateEntity(dto, status);
        return mapper.toDto(repository.update(status));
    }

    @Transactional
    public void delete(UUID id) {
        DogStatus status = find(id);
        status.setDeletedAt(Instant.now());
        repository.update(status);
    }

    private DogStatus find(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dog status not found: " + id));
    }

    private Pageable stablePageable(Pageable pageable) {
        return pageable.getSort().isSorted() ? pageable
                : Pageable.from(pageable.getNumber(), pageable.getSize(),
                        Sort.of(Sort.Order.asc("name"), Sort.Order.asc("id")));
    }
}
