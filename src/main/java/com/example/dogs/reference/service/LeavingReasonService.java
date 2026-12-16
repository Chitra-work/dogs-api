package com.example.dogs.reference.service;

import com.example.dogs.common.DuplicateResourceException;
import com.example.dogs.common.ResourceNotFoundException;
import com.example.dogs.reference.dto.LeavingReasonDto;
import com.example.dogs.reference.entity.LeavingReason;
import com.example.dogs.reference.mapper.LeavingReasonMapper;
import com.example.dogs.reference.repository.LeavingReasonRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Sort;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class LeavingReasonService {

    private final LeavingReasonRepository repository;
    private final LeavingReasonMapper mapper;

    public LeavingReasonService(LeavingReasonRepository repository,
                                LeavingReasonMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public LeavingReasonDto create(LeavingReasonDto dto) {
        if (repository.existsByName(dto.name())) {
            throw new DuplicateResourceException(
                    "Leaving reason already exists: " + dto.name());
        }
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public Page<LeavingReasonDto> list(Pageable pageable) {
        Pageable stablePageable = stablePageable(pageable);
        return repository.findByDeletedAtIsNull(stablePageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public LeavingReasonDto get(UUID id) {
        return mapper.toDto(find(id));
    }

    @Transactional
    public LeavingReasonDto update(UUID id, LeavingReasonDto dto) {
        LeavingReason reason = find(id);
        repository.findByName(dto.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Leaving reason already exists: " + dto.name());
                });
        mapper.updateEntity(dto, reason);
        return mapper.toDto(repository.update(reason));
    }

    @Transactional
    public void delete(UUID id) {
        LeavingReason reason = find(id);
        reason.setDeletedAt(Instant.now());
        repository.update(reason);
    }

    private LeavingReason find(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leaving reason not found: " + id));
    }

    private Pageable stablePageable(Pageable pageable) {
        return pageable.getSort().isSorted() ? pageable
                : Pageable.from(pageable.getNumber(), pageable.getSize(),
                        Sort.of(Sort.Order.asc("name"), Sort.Order.asc("id")));
    }
}