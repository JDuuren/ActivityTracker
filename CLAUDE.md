# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

ActivityTracker is a Spring Boot 4.1.0 (Java 21) web application for logging and tracking sporting activities.

## Commands

Use the Maven wrapper (`mvnw`/`mvnw.cmd`), not a system-installed Maven.

```
./mvnw spring-boot:run              # run the app locally
./mvnw test                         # run all tests
./mvnw test -Dtest=ClassName        # run a single test class
./mvnw test -Dtest=ClassName#method # run a single test method
./mvnw clean package                # build the jar (target/ActivityTracker-0.0.1-SNAPSHOT.jar)
```

On Windows use `mvnw.cmd` instead of `./mvnw` when not in a POSIX shell.

`docker compose up -d` builds and starts the full stack (the app plus Postgres, via the `Dockerfile`) — the app runs with the `test` profile against Postgres, reachable at `localhost:8080`.

To instead iterate on the app locally with the Maven wrapper while only Postgres runs in Docker:

```
docker compose up -d postgres       # starts Postgres on localhost:5432
SPRING_PROFILES_ACTIVE=test DB_URL=jdbc:postgresql://localhost:5432/activitytracker \
  DB_USERNAME=activitytracker DB_PASSWORD=activitytracker ./mvnw spring-boot:run
```

## Architecture

- Package root: `dev.duuren.activitytracker`, entry point `ActivityTrackerApplication`.
- Feature-based package structure: code is organized by domain feature under sub-packages (e.g. `activitylog/`), not by technical layer (no top-level `controller`/`service`/`repository` packages).
- `activitylog` package: REST endpoints and logic for saving/logging sporting activities, backed by Spring Data JPA (`ActivityLogController`, `ActivityLogService`, `ActivityLogRepository`).
- `logging` package: an `@Loggable` annotation plus AspectJ aspect (`LoggingAspect`) for method-level logging, applied to the controller.
- Dependencies: `spring-boot-starter-webmvc` (Spring MVC), `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-aspectj`, `spring-boot-h2console` + H2 (in-memory/embedded database, runtime scope), PostgreSQL JDBC driver (runtime scope).
- Datastore config is split by Spring profile: `dev` (default, set via `spring.profiles.active` in `application.properties`) uses the H2 in-memory database; `test` uses Postgres, configured through the `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` environment variables (no defaults, so a missing value fails startup rather than connecting somewhere unintended — note these are deliberately *not* named `SPRING_DATASOURCE_*`, since those names are auto-bound by Spring Boot and referencing them as a placeholder for themselves is a no-op self-reference). Activate the profile with `SPRING_PROFILES_ACTIVE=test`. `docker-compose.yml` (with the `Dockerfile`) runs the app against a local Postgres with matching `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` values — see Commands above.
- `src/test/java/...ActivityTrackerApplicationTests.java` only verifies the Spring context loads; `spring-boot-starter-webmvc-test` and `spring-boot-starter-data-jpa-test` are available for MVC slice / repository integration tests.
- `pom.xml` has empty `<license>`/`<developers>`/`<scm>` overrides — this is intentional, to stop those elements being inherited from the `spring-boot-starter-parent` POM (see `HELP.md`). Don't remove them unless you actually want that inheritance.

## Working with Claude Code

These rules apply to any Claude Code session (interactive or automated) working in this repository.

- **Never commit or push secrets.** No API keys, passwords, tokens, connection strings with embedded credentials, `.env` files, or private keys. Use Spring's externalized configuration (environment variables, `application-*.properties` overrides, a secrets manager) instead of hardcoding credentials in `application.properties` or source code. If a secret is accidentally staged, unstage it and warn the user — do not commit it "to fix later".
- **Don't commit generated/build output.** `target/`, IDE files, and anything already covered by `.gitignore` stay out of commits.
- **Confirm before destructive or hard-to-reverse git operations**: force-push, `git reset --hard`, rewriting published history, or deleting branches. Prefer creating new commits over amending pushed ones.
- **Don't push directly to `main`.** Work on a feature branch and open a pull request; let the user or CI decide when it merges.
- **Keep changes scoped to the task.** Don't refactor unrelated code, upgrade dependencies, or restructure packages as a side effect of an unrelated change.
- **Verify before declaring done**: run `./mvnw test` (and `./mvnw clean package` for build-affecting changes) before considering a change complete. Don't weaken or disable tests/coverage checks (e.g. the JaCoCo `check` rule in `pom.xml`) just to make a build pass.
- **Ask when a task is underspecified** (e.g. an issue that says it "needs to be worked out better") rather than guessing at scope.