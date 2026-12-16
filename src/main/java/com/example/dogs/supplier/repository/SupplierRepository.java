package com.example.dogs.supplier.repository;

import com.example.dogs.supplier.entity.Supplier;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface SupplierRepository extends PageableRepository<Supplier, UUID> {

    Page<Supplier> findByDeletedAtIsNull(Pageable pageable);
    Optional<Supplier> findByIdAndDeletedAtIsNull(UUID uuid);
}
