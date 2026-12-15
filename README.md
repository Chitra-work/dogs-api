## Micronaut 4.10.26 Documentation

**Requires JDK 21. Micronaut 4.10.x.**

## Schema decisions

- `leaving_date` and `leaving_reason_id` are nullable because they apply only after a dog has left.
- `badge_id` has a table-wide uniqueness constraint, so it remains unique even for soft-deleted dogs. This prevents a deleted dog's badge from being reused and preserves the audit trail.
- `NOT NULL`/required-column choices are assumptions, since the task does not specify whether every field is required. In this implementation, core fields such as `name`, `breed`, `supplier_id`, `badge_id`, `gender`, `birth_date`, `date_acquired`, and `status_id` are required.

- [User Guide](https://docs.micronaut.io/4.10.26/guide/index.html)
- [API Reference](https://docs.micronaut.io/4.10.26/api/index.html)
- [Configuration Reference](https://docs.micronaut.io/4.10.26/guide/configurationreference.html)
- [Micronaut Guides](https://guides.micronaut.io/index.html)
---

- [Shadow Gradle Plugin](https://gradleup.com/shadow/)
- [Micronaut Gradle Plugin documentation](https://micronaut-projects.github.io/micronaut-gradle-plugin/latest/)
- [GraalVM Gradle Plugin documentation](https://graalvm.github.io/native-build-tools/latest/gradle-plugin.html)
## Feature openapi documentation


- [Micronaut OpenAPI Support documentation](https://micronaut-projects.github.io/micronaut-openapi/latest/guide/index.html)


- [https://www.openapis.org](https://www.openapis.org)


## Feature micronaut-aot documentation


- [Micronaut AOT documentation](https://micronaut-projects.github.io/micronaut-aot/latest/guide/)


## Feature flyway documentation


- [Micronaut Flyway Database Migration documentation](https://micronaut-projects.github.io/micronaut-flyway/latest/guide/index.html)


- [https://flywaydb.org/](https://flywaydb.org/)


## Feature jdbc-hikari documentation


- [Micronaut Hikari JDBC Connection Pool documentation](https://micronaut-projects.github.io/micronaut-sql/latest/guide/index.html#jdbc)


## Feature serialization-jackson documentation


- [Micronaut Serialization Jackson Core documentation](https://micronaut-projects.github.io/micronaut-serialization/latest/guide/)


## Feature validation documentation


- [Micronaut Validation documentation](https://micronaut-projects.github.io/micronaut-validation/latest/guide/)


## Feature data-jdbc documentation


- [Micronaut Data JDBC documentation](https://micronaut-projects.github.io/micronaut-data/latest/guide/index.html#jdbc)


