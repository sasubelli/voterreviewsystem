# SIR Transparency Platform

Spring Boot 4.x service for Electoral Roll Summary Revision transparency workflows.

## Runtime

- Java 25 with preview features enabled
- PostgreSQL 16 with `pg_trgm`
- Hibernate 7 via Spring Boot persistence/JPA modules

Run with:

```sh
mvn spring-boot:run
```

The Maven build passes these JVM arguments to the Boot plugin:

```sh
--enable-preview -XX:+UnlockExperimentalVMOptions -XX:+UseCompactObjectHeaders
```

## CSV Ingestion

`POST /api/internal/revisions/ingest` accepts multipart field `file` and form field `revisionCycleYear`.

Expected CSV headers:

```csv
voter_id,epic_number,full_name,relative_name,age,gender,ac_code,booth_number,identity_material,status
```

The `identity_material` field is transformed into `aadhaar_secure_token` with SHA-256 inside a `ScopedValue` context and is not persisted in plaintext.

## Dashboard

Start the app and open:

```text
http://localhost:8080/
```

The dashboard uploads revision CSV files, displays ingestion delta counts, derives AC/booth selectors from the uploaded file, and renders booth-level duplicate, deceased, and high-risk modification indicators from `/api/public/dashboard`.

The old/new list comparison panel posts two CSV files to:

```text
POST /api/internal/revisions/compare
```

Multipart fields:

- `oldList`
- `newList`

The response contains summary counts and per-voter reasons for `ADDITION`, `DELETION`, and `MODIFICATION` decisions without persisting the comparison.
