# ADR-005 – Expand-only migrations so a rollback keeps the data

**Status:** accepted · **Date:** NOOK-12 · **Related:** NFR-04, R-7, rollback drill

**Context.** Replacing the image with an older one does not undo a database migration. After deploying
v0.2.0 (migration V3) a rollback to v0.1.0 runs old code on the new schema.

**Decision.** (1) Migrations only add (nullable columns, new tables, indexes); dropping or renaming is done
later in a separate release once no running version needs the old shape. (2) Flyway is configured with
`ignore-migration-patterns: "*:future"`, so an older release accepts a schema that already has newer
migrations. (3) Hibernate runs in `validate` mode: it fails fast if the schema lacks a column the code needs.

**Consequences.** + v0.1.0 can run on the V3 schema; the rollback drill (`tools/rollback_drill.sh`) checks
that the booking made before the upgrade is still visible after rolling back. − Clean-up migrations need
two releases.
