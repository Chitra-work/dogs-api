package com.example.dogs.reference.repository;

import com.example.dogs.reference.entity.KennellingCharacteristic;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface KennellingCharacteristicRepository
        extends PageableRepository<KennellingCharacteristic, UUID> {

    Page<KennellingCharacteristic> findByDeletedAtIsNull(Pageable pageable);

    Optional<KennellingCharacteristic> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByDescription(String description);

    Optional<KennellingCharacteristic> findByDescription(String description);
}
