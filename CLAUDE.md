# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

ActivityTracker is a Spring Boot 4.1.0 (Java 21) web application for logging and tracking sporting activities. It is in early scaffolding stage — most functionality has not been implemented yet.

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

## Architecture

- Package root: `dev.duuren.activitytracker`, entry point `ActivityTrackerApplication`.
- Feature-based package structure: code is organized by domain feature under sub-packages (e.g. `activitylog/`), not by technical layer (no top-level `controller`/`service`/`repository` packages).
- Mixed-language build: most code is Java under `src/main/java`, but some classes live under `src/main/kotlin` (e.g. the `ActivityLog` JPA entity) mirroring the same package layout. `kotlin-maven-plugin` compiles Kotlin first (`process-sources`/`process-test-sources` phases) so Java sources can depend on Kotlin classes; `maven-compiler-plugin`'s default executions are disabled and rebound to run after Kotlin. JPA entities written in Kotlin use the `jpa` compiler-plugin preset (`kotlin-maven-noarg`, all-open + no-arg for `@Entity`/`@Embeddable`/`@MappedSuperclass`) so they stay non-final with a synthetic no-arg constructor, and use `@field:` use-site targets on JPA annotations to preserve field-access semantics matching the Java entities.
- `activitylog` package: intended to hold the REST endpoints and logic for saving/logging sporting activities (`ActivityLogController` is currently a stub — see the comment in that file for its intended purpose).
- Dependencies: `spring-boot-starter-webmvc` (Spring MVC), `spring-boot-h2console` + H2 (in-memory/embedded database, runtime scope). No persistence (JPA/JDBC starter) or database schema has been added yet, so data access code doesn't exist yet.
- `src/test/java/...ActivityTrackerApplicationTests.java` only verifies the Spring context loads; `spring-boot-starter-webmvc-test` is available for MVC slice/integration tests.
- `pom.xml` has empty `<license>`/`<developers>`/`<scm>` overrides — this is intentional, to stop those elements being inherited from the `spring-boot-starter-parent` POM (see `HELP.md`). Don't remove them unless you actually want that inheritance.