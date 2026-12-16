package com.example.dogs.dog.service;

import com.example.dogs.dog.dto.DogRequest;
import com.example.dogs.dog.dto.DogResponse;
import com.example.dogs.dog.entity.Dog;
import com.example.dogs.dog.mapper.DogMapper;
import com.example.dogs.dog.repository.DogRepository;
import com.example.dogs.common.DuplicateResourceException;
import com.example.dogs.common.InvalidRequestException;
import com.example.dogs.common.ResourceNotFoundException;
import com.example.dogs.reference.entity.DogStatus;
import com.example.dogs.reference.entity.KennellingCharacteristic;
import com.example.dogs.reference.entity.LeavingReason;
import com.example.dogs.reference.repository.DogStatusRepository;
import com.example.dogs.reference.repository.KennellingCharacteristicRepository;
import com.example.dogs.reference.repository.LeavingReasonRepository;
import com.example.dogs.supplier.entity.Supplier;
import com.example.dogs.supplier.repository.SupplierRepository;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Sort;
import jakarta.inject.Singleton;
import io.micronaut.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class DogService {

    private static final String STATUS_LEFT = "Left";

    private final DogRepository dogs;
    private final SupplierRepository suppliers;
    private final DogStatusRepository statuses;
    private final LeavingReasonRepository leavingReasons;
    private final KennellingCharacteristicRepository characteristics;
    private final DogMapper mapper;

    public DogService(DogRepository dogs,
                      SupplierRepository suppliers,
                      DogStatusRepository statuses,
                      LeavingReasonRepository leavingReasons,
                      KennellingCharacteristicRepository characteristics,
                      DogMapper mapper) {
        this.dogs = dogs;
        this.suppliers = suppliers;
        this.statuses = statuses;
        this.leavingReasons = leavingReasons;
        this.characteristics = characteristics;
        this.mapper = mapper;
    }


    @Transactional
    public DogResponse create(DogRequest request) {
        validate(request);
        if (dogs.existsByBadgeId(request.badgeId())) {
            throw new DuplicateResourceException("Badge id already in use: " + request.badgeId());
        }
        Dog saved = dogs.save(mapper.toEntity(request));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DogResponse get(UUID id) {
        return toResponse(findActive(id));
    }

    @Transactional(readOnly = true)
    public Page<DogResponse> list(@Nullable String filter, Pageable pageable) {
        Pageable stablePageable = pageable.getSort().isSorted() ? pageable
                : Pageable.from(pageable.getNumber(), pageable.getSize(),
                        Sort.of(Sort.Order.asc("name"), Sort.Order.asc("id")));
        Page<Dog> page;

        if (filter == null || filter.isBlank()) {
            page = dogs.findByDeletedAtIsNull(stablePageable);
        } else {
            String pattern = "%" + filter.trim().toLowerCase() + "%";
            page = dogs.search(pattern, stablePageable);
        }
        return page.map(this::toResponse);
    }

    @Transactional
    public DogResponse update(UUID id, DogRequest request) {
        Dog dog = findActive(id);
        validate(request);

        boolean badgeTaken = dogs.findByBadgeId(request.badgeId())
                .filter(other -> !other.getId().equals(id))
                .isPresent();
        if (badgeTaken) {
            throw new DuplicateResourceException("Badge id already in use: " + request.badgeId());
        }

        mapper.updateEntity(request, dog);
        return toResponse(dogs.update(dog));
    }

    @Transactional
    public void delete(UUID id) {
        Dog dog = findActive(id);
        dog.setDeletedAt(Instant.now());
        dogs.update(dog);
    }

    private void validate(DogRequest r) {

        DogStatus status = activeStatus(r.statusId());
        activeSupplier(r.supplierId());

        if (r.leavingReasonId() != null) {
            activeLeavingReason(r.leavingReasonId());
        }
        if (r.kennellingCharacteristicId() != null) {
            activeCharacteristic(r.kennellingCharacteristicId());
        }

        if (r.dateAcquired().isBefore(r.birthDate())) {
            throw new InvalidRequestException("dateAcquired cannot be before birthDate");
        }

        boolean left = STATUS_LEFT.equalsIgnoreCase(status.getName());
        if (left) {
            if (r.leavingDate() == null || r.leavingReasonId() == null) {
                throw new InvalidRequestException(
                        "leavingDate and leavingReasonId are required when the status is Left");
            }
            if (r.leavingDate().isBefore(r.dateAcquired())) {
                throw new InvalidRequestException("leavingDate cannot be before dateAcquired");
            }
        } else if (r.leavingDate() != null || r.leavingReasonId() != null) {
            throw new InvalidRequestException(
                    "leavingDate and leavingReasonId are only allowed when the status is Left");
        }
    }


    private Dog findActive(UUID id) {
        return dogs.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dog not found: " + id));
    }

    private Supplier activeSupplier(UUID id) {
        return suppliers.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new InvalidRequestException("Unknown supplierId: " + id));
    }

    private DogStatus activeStatus(UUID id) {
        return statuses.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new InvalidRequestException("Unknown statusId: " + id));
    }

    private LeavingReason activeLeavingReason(UUID id) {
        return leavingReasons.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new InvalidRequestException("Unknown leavingReasonId: " + id));
    }

    private KennellingCharacteristic activeCharacteristic(UUID id) {
        return characteristics.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new InvalidRequestException(
                        "Unknown kennellingCharacteristicId: " + id));
    }

    private DogResponse toResponse(Dog dog) {
        String supplierName = suppliers.findById(dog.getSupplierId())
                .map(Supplier::getName).orElse(null);
        String statusName = statuses.findById(dog.getStatusId())
                .map(DogStatus::getName).orElse(null);
        String leavingReasonName = dog.getLeavingReasonId() == null ? null
                : leavingReasons.findById(dog.getLeavingReasonId())
                .map(LeavingReason::getName).orElse(null);
        String characteristic = dog.getKennellingCharacteristicId() == null ? null
                : characteristics.findById(dog.getKennellingCharacteristicId())
                .map(KennellingCharacteristic::getDescription).orElse(null);
        return mapper.toResponse(dog, supplierName, statusName, leavingReasonName, characteristic);
    }
}