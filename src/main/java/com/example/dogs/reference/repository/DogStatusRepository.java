package com.example.dogs.reference.repository;

import com.example.dogs.reference.entity.DogStatus;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface DogStatusRepository extends PageableRepository<DogStatus, UUID> {

    Page<DogStatus> findByDeletedAtIsNull(Pageable pageable);

    Optional<DogStatus> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByName(String name);

    Optional<DogStatus> findByName(String name);
}

