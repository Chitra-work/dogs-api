package com.example.dogs.dog.repository;

import com.example.dogs.dog.entity.Dog;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface DogRepository extends PageableRepository<Dog, UUID> {

    Page<Dog> findByDeletedAtIsNull(Pageable pageable);

    Optional<Dog> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByBadgeId(String badgeId);

    Optional<Dog> findByBadgeId(String badgeId);

    @Query(value = """
           SELECT dog_.* FROM dog dog_
           WHERE dog_.deleted_at IS NULL
            AND (LOWER(dog_.name) LIKE :pattern
                OR LOWER(dog_.breed) LIKE :pattern
                OR dog_.supplier_id IN (SELECT id from supplier WHERE LOWER(name) LIKE :pattern))
           """,
           countQuery = """
           SELECT COUNT(*) FROM dog dog_
           WHERE dog_.deleted_at IS NULL
             AND (LOWER(dog_.name) LIKE :pattern
                 OR LOWER(dog_.breed) LIKE :pattern
                 OR dog_.supplier_id IN (SELECT id from supplier WHERE LOWER(name) LIKE :pattern))
           """)
    Page<Dog> search(String pattern, Pageable pageable);
}
