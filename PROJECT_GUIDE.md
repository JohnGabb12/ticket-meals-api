# Project Guide

This guide describes the files currently present in this repository and gives a practical overview of how Spring Boot applications are commonly organized and prepared for production.

## What this project is today

This is a small Spring Boot starter project. It has an application entry point, a default application-name setting, and a test that checks whether the Spring application context starts. It does not yet contain application features such as REST controllers, domain models, database entities, repositories, or business services.

The build currently uses Spring Boot `4.2.0`, Gradle `9.9.4` through the Gradle Wrapper, and a Java toolchain set to `27`. The build declares Spring Data JPA and Spring Data REST, but it does not declare a database driver or define entities or repositories. Those dependencies alone do not make this a configured production database application.

## Repository map

```text
springbootstudy/
├── .gitattributes
├── .gitignore
├── HELP.md
├── PROJECT_GUIDE.md
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── springbootstudy.iml
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/com/johngabb/springbootstudy/
│   │   │   └── SpringbootstudyApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/johngabb/springbootstudy/
│           └── SpringbootstudyApplicationTests.java
├── .gradle/       (generated local Gradle state)
└── .idea/         (IntelliJ IDEA project settings)
```

## Folders and files

### Application and test source

- `src/main/java/` contains production Java source. Its package path, `com/johngabb/springbootstudy/`, follows the Java package name.
- `src/main/java/com/johngabb/springbootstudy/SpringbootstudyApplication.java` is the Spring Boot entry point. Its `main` method starts the application; `@SpringBootApplication` enables Boot auto-configuration and component scanning from this package downward.
- `src/main/resources/` contains resources loaded by the application, such as configuration files and static assets.
- `src/main/resources/application.properties` sets `spring.application.name` to `springbootstudy`. No database, server, security, or environment-specific settings are defined here yet.
- `src/test/java/` contains Java tests kept separate from production source.
- `src/test/java/com/johngabb/springbootstudy/SpringbootstudyApplicationTests.java` contains a `@SpringBootTest` test whose `contextLoads` method verifies that the application context can start.

### Gradle build files

- `build.gradle` applies the Java, Spring Boot, and Spring dependency-management plugins; sets the project group, version, and description; selects Java toolchain `27`; uses Maven Central; declares JPA and Data REST dependencies; and configures tests to use JUnit Platform.
- `settings.gradle` names the Gradle root project `springbootstudy`.
- `gradlew` is the Unix-like Gradle Wrapper launch script.
- `gradlew.bat` is the Windows Gradle Wrapper launch script.
- `gradle/wrapper/gradle-wrapper.jar` is the small binary that starts the wrapper. It lets developers use the project-pinned Gradle distribution without installing Gradle globally.
- `gradle/wrapper/gradle-wrapper.properties` identifies the Gradle distribution URL (`9.9.4`) and wrapper download/cache settings.

### Other root files

- `.gitattributes` sets line-ending behavior for the Unix wrapper and Windows batch files, and marks JAR files as binary.
- `.gitignore` excludes generated build output, Gradle state, and common IDE files. It also explicitly ignores `HELP.md`.
- `HELP.md` is the Spring Initializr-style getting-started note with links to Gradle, Spring Boot, JPA, and Spring Data REST documentation. The current `.gitignore` excludes it from Git by default.
- `PROJECT_GUIDE.md` (this file) explains the repository and summarizes production-oriented Spring Boot practices.
- `springbootstudy.iml` is an IntelliJ IDEA module descriptor. The `*.iml` ignore rule means this is generally local IDE metadata rather than a file teams need to share.

### Local/generated directories

- `.gradle/` contains machine/build-specific Gradle state, such as caches, checksums, lock files, and build history. It is generated locally and ignored by `.gitignore`; it is not application source.
- `.idea/` contains IntelliJ IDEA project metadata. The files found here are:
  - `.idea/.gitignore` tells Git which IDE workspace files to ignore.
  - `.idea/compiler.xml` records IDE compiler options, including bytecode target `27` and the `-parameters` option.
  - `.idea/gradle.xml` records the Gradle project linked in IntelliJ.
  - `.idea/misc.xml` records the IDE project language/JDK level and output directory.
  - `.idea/workspace.xml` stores local workspace state, such as run configurations and UI/task state; it is usually user-specific and should not be treated as application configuration.

## A production-oriented Spring Boot structure

There is no single layout used by every company. A small service can use a simple layered layout; larger teams often organize code by business feature, with layers inside each feature. For example:

```text
src/main/java/com/company/orders/
├── OrdersApplication.java
├── order/
│   ├── api/             # HTTP controllers and request/response DTOs
│   ├── application/     # use cases and transaction boundaries
│   ├── domain/          # business rules and domain types
│   └── infrastructure/  # database, messaging, and external-service adapters
└── shared/              # genuinely cross-feature concerns only
```

Common conventions include:

- Keep the `@SpringBootApplication` class near the root package so component scanning covers the application packages.
- Keep controllers focused on HTTP concerns: validate input, call an application/service operation, and return a deliberate response. Keep business rules out of controllers.
- Put use-case orchestration and transaction boundaries in services/application code. Keep persistence behind repositories or adapters, and avoid returning database entities as public API contracts.
- Use request/response DTOs with validation for external APIs; centralize consistent error responses rather than exposing internal exception details.
- Prefer constructor injection, small cohesive classes, descriptive names, and explicit boundaries. Add comments where they explain non-obvious decisions rather than restating the code.
- Keep configuration external to the artifact. Use configuration properties and environment-specific deployment settings; do not commit credentials, private keys, or production secrets. Use a secrets manager or the organization’s approved secret-delivery system.
- Use database schema migrations such as Flyway or Liquibase for controlled schema changes. Pick and configure the intended database driver and connection pool explicitly.
- Expose Spring Data REST repositories only when that API behavior is intentional and secured. For many business APIs, teams prefer explicit controllers and DTOs so their HTTP contract stays deliberate.

## How companies commonly set up Spring Boot

Practices differ by organization, but a typical service setup looks like this:

1. **Start from an approved template.** Generate a project with Spring Initializr or an internal template, choose a supported JDK and Spring Boot version, and select only the needed starters. This project uses Gradle; its wrapper scripts and wrapper properties make local and CI builds use the same Gradle distribution.
2. **Make the build repeatable.** Commit the wrapper, use Spring Boot's dependency management for compatible dependency versions, and define the Java toolchain and build checks consistently. Teams commonly add formatting/lint rules and dependency/security checks.
3. **Separate configuration from code.** Keep safe defaults in application configuration. Supply environment-specific values at deploy time, and deliver secrets through a secret manager or platform integration rather than source control. Profiles can select behavior, but should not be used as a place to store secrets.
4. **Build a test pyramid.** Use unit tests for business rules, focused Spring tests for web or persistence boundaries, and a smaller number of integration tests for wiring and external integrations. Testcontainers is commonly used when integration tests need a real database or service in an isolated environment.
5. **Automate CI.** A pull-request pipeline typically compiles and tests, checks formatting and dependencies, and builds a versioned artifact or container image. Teams may also publish test reports, an SBOM, and signed/provenance metadata according to their policies.
6. **Deploy with operational safeguards.** Run the app as a non-root container where possible, configure resource limits and graceful shutdown, provide health/readiness checks, and use centralized structured logs, metrics, and tracing. Deployments commonly use a managed container platform or Kubernetes with staged rollout and rollback practices.
7. **Protect and operate the service.** Configure authentication/authorization, TLS and network boundaries, least-privilege database access, timeouts, and safe error handling. Monitor service health and business-relevant signals; keep framework and dependency updates in a regular maintenance process.

Production readiness depends on the application and its operating environment; adding Spring Boot dependencies alone does not provide these controls.

## Running this project

From the repository root on Windows, run:

```powershell
.\gradlew.bat test
```

To start the application locally:

```powershell
.\gradlew.bat bootRun
```

The equivalent Unix-like wrapper command is `./gradlew test` or `./gradlew bootRun`.

## Further reading

- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/4.2.0/reference/)
- [Spring Boot Gradle Plugin](https://docs.spring.io/spring-boot/4.2.0/gradle-plugin)
- [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [Spring Data JPA](https://docs.spring.io/spring-boot/4.2.0/reference/data/sql.html#data.sql.jpa-and-spring-data)