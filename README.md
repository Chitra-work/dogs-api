# Dogs API

REST API for managing dogs, suppliers, and dog reference values.

## Requirements and running

- JDK 21
- Micronaut 4.10.x

```bash
./gradlew test
./gradlew run
```

The application uses H2 and Flyway migrations for a zero-setup local run. PostgreSQL is the intended production database.

## API

All endpoints are under `/api/dogs` and use JSON.

| Resource | Path |
|---|---|
| Dogs | `/api/dogs/dogs` |
| Suppliers | `/api/dogs/suppliers` |
| Dog statuses | `/api/dogs/statuses` |
| Leaving reasons | `/api/dogs/leaving-reasons` |
| Kennelling characteristics | `/api/dogs/kennelling-characteristics` |

Each resource supports `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, and `DELETE /{id}`. List endpoints support pagination, for example `?page=0&size=20`.

The dog list accepts an optional `filter` query parameter. It does a case-insensitive partial match against dog name, breed, and supplier name:

```text
GET /api/dogs/dogs?filter=rex&page=0&size=20
```

## Assumptions and decisions

- Statuses, leaving reasons, and kennelling characteristics are database tables rather than Java enums because the task calls these values variable and asks for APIs to manage them.
- A dog has at most one kennelling characteristic. The schema stores one optional characteristic ID per dog.
- Dog filtering is a case-insensitive partial match on name, breed, or supplier name.
- `PUT` replaces the full set of writable fields. Required fields must be supplied; optional leaving and kennelling fields may be `null` or omitted.
- H2 is used locally for zero-setup development and tests. PostgreSQL is the production choice.
- Soft-deleted records stay in the database. Unique constraints cover deleted rows too, so dog badges and reference-value names/descriptions remain reserved after deletion. Supplier names are not unique.
- `leaving_date` and `leaving_reason_id` are nullable because they apply only after a dog has left.
- Core dog fields are required. The task does not specify which fields are required, so this is an implementation assumption.
- Authorization is not required by the task. For a deployed service, I would add Micronaut Security and define access rules for these routes.

## What I'd do next

- Add PostgreSQL integration tests and explicit indexes for frequently queried foreign keys and search fields.
- Make the special `Left` status a stable code or protect it from being renamed/deleted; the current rule recognizes it by name.
- Translate database uniqueness violations from concurrent requests into consistent `409 Conflict` responses.
- Reduce per-dog related-record lookups when listing many dogs, for example with a join-based query.
- Add authorization if the API is exposed beyond a trusted environment.
