package com.example.dogs.reference.service;

import com.example.dogs.common.DuplicateResourceException;
import com.example.dogs.common.ResourceNotFoundException;
import com.example.dogs.reference.dto.KennellingCharacteristicDto;
import com.example.dogs.reference.entity.KennellingCharacteristic;
import com.example.dogs.reference.mapper.KennellingCharacteristicMapper;
import com.example.dogs.reference.repository.KennellingCharacteristicRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Sort;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class KennellingCharacteristicService {

    private final KennellingCharacteristicRepository repository;
    private final KennellingCharacteristicMapper mapper;

    public KennellingCharacteristicService(
            KennellingCharacteristicRepository repository,
            KennellingCharacteristicMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public KennellingCharacteristicDto create(
            KennellingCharacteristicDto dto) {
        if (repository.existsByDescription(dto.description())) {
            throw new DuplicateResourceException(
                    "Kennelling characteristic already exists: "
                            + dto.description());
        }
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public Page<KennellingCharacteristicDto> list(Pageable pageable) {
        Pageable stablePageable = stablePageable(pageable);
        return repository.findByDeletedAtIsNull(stablePageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public KennellingCharacteristicDto get(UUID id) {
        return mapper.toDto(find(id));
    }

    @Transactional
    public KennellingCharacteristicDto update(
            UUID id, KennellingCharacteristicDto dto) {
        KennellingCharacteristic characteristic = find(id);
        repository.findByDescription(dto.description())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Kennelling characteristic already exists: "
                                    + dto.description());
                });
        mapper.updateEntity(dto, characteristic);
        return mapper.toDto(repository.update(characteristic));
    }

    @Transactional
    public void delete(UUID id) {
        KennellingCharacteristic characteristic = find(id);
        characteristic.setDeletedAt(Instant.now());
        repository.update(characteristic);
    }

    private KennellingCharacteristic find(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Kennelling characteristic not found: " + id));
    }

    private Pageable stablePageable(Pageable pageable) {
        return pageable.getSort().isSorted() ? pageable
                : Pageable.from(pageable.getNumber(), pageable.getSize(),
                        Sort.of(Sort.Order.asc("description"), Sort.Order.asc("id")));
    }
}