package com.example.dogs.reference.repository;

import com.example.dogs.reference.entity.LeavingReason;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface LeavingReasonRepository extends PageableRepository<LeavingReason, UUID> {

    Page<LeavingReason> findByDeletedAtIsNull(Pageable pageable);

    Optional<LeavingReason> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByName(String name);

    Optional<LeavingReason> findByName(String name);
}
