# Smart Job Portal

Smart Job Portal is a Maven multi-module Spring Boot project for a job-search and recruitment platform. The repository contains shared libraries and several independently configurable business microservices backed by PostgreSQL.

## Project Status

| Area                                       | Status                                                                                            |
| ------------------------------------------ | ------------------------------------------------------------------------------------------------- |
| User authentication and management         | Implemented                                                                                       |
| Company profiles and administration        | Implemented                                                                                       |
| Jobs, categories, skills, tags, and search | Implemented                                                                                       |
| Resumes and resume sections                | Implemented                                                                                       |
| Job applications and application notes     | Implemented                                                                                       |
| Preference service                         | Module and basic home endpoint only; no preference domain implemented                             |
| Spring Cloud infrastructure modules        | `cloud` is an empty Maven aggregator; no gateway, config, or discovery server modules are present |
| Redis and Kafka                            | Not implemented; only reserved environment placeholders exist                                     |
| React frontend                             | Not present                                                                                       |
| AI and MCP services                        | Not implemented; Spring AI BOM is managed in the parent POM only                                  |

## Architecture

```mermaid
flowchart LR
    USER[User Service :8081]
    COMPANY[Company Service :8082]
    JOB[Job Service :8083]
    RESUME[Resume Service :8084]
    APP[Application Service :8085]
    PREF[Preference Service :8086]

    USERDB[(smart_job_user)]
    COMPANYDB[(smart_job_company)]
    JOBDB[(smart_job_job)]
    RESUMEDB[(smart_job_resume)]
    APPDB[(smart_job_application)]

    USER --> USERDB
    COMPANY --> COMPANYDB
    JOB --> JOBDB
    RESUME --> RESUMEDB
    APP --> APPDB

    JOB -->|REST /ownership and /eligibility| COMPANY
    APP -->|REST| USER
    APP -->|REST| COMPANY
    APP -->|REST| JOB
    APP -->|REST| RESUME
```

The implemented services use separate PostgreSQL databases. Synchronization between services is currently through Spring `RestClient`; discovery and message brokers are not configured.

## Technology Stack

- Java 25
- Spring Boot 4.1.2
- Spring Cloud dependency management 2025.1.4
- Spring Data JPA and Hibernate
- Spring MVC / Spring Web MVC
- Spring Security and OAuth2 Resource Server
- JJWT 0.13.0 with RSA public-key validation
- PostgreSQL JDBC
- Lombok
- Jakarta Bean Validation
- Maven multi-module build
- Spring Boot Actuator
- dotenv-java 3.2.0

Spring AI 2.0.2 is declared in the parent dependency-management section, but no Spring AI dependency or AI service implementation is present.

## Prerequisites

- JDK 25
- Maven 3.9 or newer
- PostgreSQL 16 or compatible
- Git
- Docker is optional; the project does not include a Docker Compose file

## Complete Project Structure

```text
.
├── pom.xml                         # Root parent, modules, and dependency management
├── README.md
├── .env.example                   # Local environment-variable template
├── docs/
│   └── API.md                    # Complete implemented REST API reference
├── cloud/
│   └── pom.xml                    # Empty Spring Cloud infrastructure aggregator
├── common-lib/
│   ├── pom.xml
│   └── src/main/java/com/kaveks/commonlib/
│       ├── domain/                # User, company, job, resume, and application enums
│       └── dto/                   # Shared request and response models
├── common-web/
│   ├── pom.xml
│   ├── src/main/java/com/kaveks/commonweb/
│   │   ├── security/              # JWT, public-key, role, and handler configuration
│   │   ├── exception/             # Global and downstream exception handling
│   │   └── http/                  # Shared HTTP/RestClient support
│   └── src/main/resources/META-INF/spring/
└── services/
    ├── pom.xml                    # Business-service aggregator
    ├── userservice/               # com.kaveks.userservice
    ├── companyservice/            # com.kaveks.companyservice
    ├── jobservice/                # com.kaveks.jobservice
    ├── resumeservice/             # com.kaveks.resumeservice
    ├── applicationservice/        # com.kaveks.applicationservice
    └── preferenceservice/         # com.kaveks.preferenceservice; currently a stub
```

## Microservices

| Module               | Package                         |   Port | Database                                                                                            | Responsibility                                                                                                        |
| -------------------- | ------------------------------- | -----: | --------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- |
| `userservice`        | `com.kaveks.userservice`        | `8081` | `smart_job_user`                                                                                    | Signup, login, JWT issuance, profile management, activation and suspension                                            |
| `companyservice`     | `com.kaveks.companyservice`     | `8082` | `smart_job_company`                                                                                 | Company CRUD, ownership checks, eligibility, verification, suspension and deletion                                    |
| `jobservice`         | `com.kaveks.jobservice`         | `8083` | `smart_job_job`                                                                                     | Jobs, categories, skills, tags, filtering/search, and company validation                                              |
| `resumeservice`      | `com.kaveks.resumeservice`      | `8084` | `smart_job_resume`                                                                                  | Resumes and personal-info, summary, education, experience, project, skill, language, certification and award sections |
| `applicationservice` | `com.kaveks.applicationservice` | `8085` | `smart_job_application`                                                                             | Candidate applications, company views, status updates, withdrawals, starring and employer notes                       |
| `preferenceservice`  | `com.kaveks.preferenceservice`  | `8086` | Configured in code as `smart_job_application` in YAML, but preference implementation is not present | Spring Boot module with a basic `/preferences` text response only                                                     |

### Shared modules

- `common-lib`: shared domain enums and DTOs under `com.kaveks.commonlib`; it does not contain a running application.
- `common-web`: shared Spring Security, JWT decoding, role authorization, REST and exception handling under `com.kaveks.commonweb`.

## Database Configuration

Each service uses PostgreSQL through Spring Data JPA. The configured defaults are:

| Service     | Default JDBC URL                                                                  |
| ----------- | --------------------------------------------------------------------------------- |
| User        | `jdbc:postgresql://localhost:5432/smart_job_user`                                 |
| Company     | `jdbc:postgresql://localhost:5432/smart_job_company`                              |
| Job         | `jdbc:postgresql://localhost:5432/smart_job_job`                                  |
| Resume      | `jdbc:postgresql://localhost:5432/smart_job_resume`                               |
| Application | `jdbc:postgresql://localhost:5432/smart_job_application`                          |
| Preference  | YAML currently points to `jdbc:postgresql://localhost:5432/smart_job_application` |

Create at least the databases used by the services you start:

```sql
CREATE DATABASE smart_job_user;
CREATE DATABASE smart_job_company;
CREATE DATABASE smart_job_job;
CREATE DATABASE smart_job_resume;
CREATE DATABASE smart_job_application;
```

Example local PostgreSQL container:

```bash
docker run --name smart-job-postgres \
  -e POSTGRES_USER=smartjobs \
  -e POSTGRES_PASSWORD='CHANGE_ME' \
  -p 5432:5432 \
  -d postgres:16
```

Hibernate defaults to `validate` in each service YAML unless `JPA_DDL_AUTO` is supplied. The template suggests `update` for local development, but a migration strategy is not present. Use `update` only for disposable/local databases.

Unknown JSON properties are rejected because each service sets `spring.jackson.deserialization.fail-on-unknown-properties=true`.

## Environment Variables

Copy the template:

```bash
cp .env.example .env
```

The application entry points load `.env` from the current directory using dotenv-java. Environment variables and JVM system properties take precedence over matching `.env` values.

### Shared variables

| Variable               | Purpose                                                                                   |
| ---------------------- | ----------------------------------------------------------------------------------------- |
| `DB_USERNAME`          | PostgreSQL username                                                                       |
| `DB_PASSWORD`          | PostgreSQL password                                                                       |
| `JPA_DDL_AUTO`         | Hibernate DDL mode, for example `validate` or `update`                                    |
| `JWT_KEY_DIRECTORY`    | RSA key directory used by the user service; default `${user.home}/.smart-job-portal/keys` |
| `JWT_PRIVATE_KEY_PATH` | Optional private RSA key path                                                             |
| `JWT_PUBLIC_KEY_PATH`  | Public RSA key path used by all services that validate JWTs                               |

### Implemented service variables

| Variable               | Default or role                                      |
| ---------------------- | ---------------------------------------------------- |
| `USER_SERVICE_PORT`    | `8081`                                               |
| `USER_DB_URL`          | `jdbc:postgresql://localhost:5432/smart_job_user`    |
| `COMPANY_SERVICE_PORT` | `8082`                                               |
| `COMPANY_DB_URL`       | `jdbc:postgresql://localhost:5432/smart_job_company` |
| `JOB_SERVICE_PORT`     | `8083`                                               |
| `JOB_DB_URL`           | `jdbc:postgresql://localhost:5432/smart_job_job`     |
| `COMPANY_SERVICE_URL`  | `http://localhost:8082`; used by the job service     |
| `RESUME_SERVICE_PORT`  | `8084`                                               |
| `RESUME_DB_URL`        | `jdbc:postgresql://localhost:5432/smart_job_resume`  |

The application and preference entry points have additional names not fully aligned with `.env.example`:

- Application YAML reads `APPLICATIONS_SERVICE_PORT` and `APPLICATIONS_DB_URL`, while `.env.example` defines `APPLICATION_SERVICE_PORT` and `APPLICATION_DB_URL`.
- Preference YAML reads `PREFERENCE_SERVICE_PORT`, `PREFERENCE_DB_URL`, and service URLs, but it currently uses `smart_job_application` as its fallback database URL.

### Reserved placeholders

`.env.example` also contains placeholders for unimplemented Redis, Kafka, API gateway, Eureka, Config Server, AI, MCP, notification, frontend, application, and preference infrastructure. They do not enable corresponding runtime behavior.

Do not commit `.env`, private keys, passwords, or real provider credentials.

## Authentication and Authorization

### Authentication

- `POST /api/v1/auth/signup` and `POST /api/v1/auth/login` are configured as public endpoints.
- Passwords are encoded with BCrypt.
- Signup does not allow public creation of `ROLE_ADMIN` accounts.
- The user service generates an RSA key pair or loads existing PEM keys from `JWT_PRIVATE_KEY_PATH` and `JWT_PUBLIC_KEY_PATH`.
- Access tokens are signed with RS256 and contain:
  - `sub`: numeric user ID
  - `roles`: a list containing the user's single role
  - `iss`: `smart-job-portal`
  - `iat` and `exp`
- The configured access-token lifetime is 15 minutes.
- Other services validate tokens with the shared RSA public key.
- A JWT authority converter reads the `roles` claim without adding a `ROLE_` prefix.

### Roles

- `ROLE_ADMIN`
- `ROLE_EMPLOYER`
- `ROLE_JOB_SEEKER`

`@AllowedRoles` provides method-level or class-level role checks. Signup and login are the only explicitly public endpoints in the shared security configuration. The remaining endpoints require a valid JWT unless a future service-specific security configuration changes that chain.

## API Endpoints

The complete implemented API reference is maintained in [docs/API.md](docs/API.md).

## Inter-service Communication

- Job service calls company service `GET /api/v1/companies/{id}/ownership` and `GET /api/v1/companies/{id}/eligibility` with Spring `RestClient`.
- Application service calls user, company, job, and resume services through dedicated `RestClient` beans.
- Application service calls:
  - `/api/v1/users/{id}`
  - `/api/v1/companies/my` and `/api/v1/companies/{id}`
  - `/api/v1/jobs/{id}`
  - `/api/v1/resumes/{id}`
- Eureka discovery is disabled in the service YAML files and no discovery server module exists.
- No Kafka producer/consumer or Redis integration is implemented.

## Building and Testing

Build the full Maven reactor:

```bash
mvn clean install
```

Package without tests:

```bash
mvn clean package -DskipTests
```

Run tests:

```bash
mvn test
```

Test one module:

```bash
mvn -pl services/userservice test
```

Build a service with its required modules:

```bash
mvn -pl services/jobservice -am clean package -DskipTests
```

## Running the Services

Run commands from the repository root so dotenv can read the root `.env`.

```bash
mvn -pl services/userservice -am spring-boot:run
mvn -pl services/companyservice -am spring-boot:run
mvn -pl services/jobservice -am spring-boot:run
mvn -pl services/resumeservice -am spring-boot:run
mvn -pl services/applicationservice -am spring-boot:run
mvn -pl services/preferenceservice -am spring-boot:run
```

Run each in a separate terminal. Default URLs:

- User: `http://localhost:8081`
- Company: `http://localhost:8082`
- Job: `http://localhost:8083`
- Resume: `http://localhost:8084`
- Application: `http://localhost:8085`
- Preference: `http://localhost:8086`

For application and preference, verify the YAML variable names and database configuration above before relying on `.env.example` values.

The user, company, job, resume, application, and preference YAML files contain Actuator configuration, but only `userservice` declares `spring-boot-starter-actuator` in its POM. Therefore, health and probe endpoints are reliably documented only for the user service:

- `/actuator/health`
- `/actuator/health/liveness`
- `/actuator/health/readiness`
- `/actuator/info`

## Setup Notes

1. Create the PostgreSQL databases needed by the services you plan to run.
2. Copy `.env.example` to `.env` and replace `DB_PASSWORD` and key paths.
3. Start PostgreSQL and ensure `DB_USERNAME`, `DB_PASSWORD`, and the selected database URLs are available.
4. Start the user service first if JWT keys must be generated before
