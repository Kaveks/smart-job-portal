# Smart Job Portal

Smart Job Portal is an evolving AI-powered job-search and recruitment platform built as a Maven multi-module, microservice-oriented system.

The repository currently contains four business services, shared libraries, and Spring Cloud dependencies prepared for future discovery and configuration infrastructure. The architecture is being extended toward an API gateway, event-driven communication, Redis caching, a React 19 frontend, and AI features that remain independent of any one model or provider.

## Project Status

| Area | Status |
|---|---|
| User authentication and user management | Implemented |
| Company management | Implemented |
| Job, category, skill, tag, and search management | Implemented |
| Resume and resume-section management | Implemented |
| Application service | Planned |
| Preference service | Planned |
| AI service and MCP integration | Planned |
| Notification service | Planned |
| API gateway | Planned |
| Config and discovery infrastructure | Dependency/configuration support present; servers not yet included |
| Kafka | Planned |
| Redis | Planned |
| React 19 frontend | Planned |

## Current Architecture

```mermaid
flowchart LR
    UI[React 19 - planned]
    GW[API Gateway - planned]

    USER[User Service :8081]
    COMPANY[Company Service :8082]
    JOB[Job Service :8083]
    RESUME[Resume Service :8084]

    APP[Application Service :8085 - planned]
    PREF[Preference Service :8086 - planned]
    AI[AI Service :8087 - planned]
    NOTIFY[Notification Service :8088 - planned]

    PG[(PostgreSQL databases)]
    REDIS[(Redis - planned)]
    KAFKA[Apache Kafka - planned]

    UI --> GW
    GW --> USER
    GW --> COMPANY
    GW --> JOB
    GW --> RESUME

    USER --> PG
    COMPANY --> PG
    JOB --> PG
    RESUME --> PG

    KAFKA -.-> APP
    KAFKA -.-> PREF
    KAFKA -.-> AI
    KAFKA -.-> NOTIFY
    REDIS -.-> JOB
    REDIS -.-> AI
```

The database strategy follows database-per-service isolation: each service uses its own pre-created PostgreSQL database instead of sharing one database.

## Technology Stack

### Backend

- Java 25
- Spring Boot 4.1.2
- Spring Cloud 2025.1.4
- Spring Data JPA and Hibernate
- Spring Security and OAuth2 Resource Server
- Spring Cloud Config Client and Netflix Eureka Client dependencies
- Spring AI BOM 2.0.2 as a foundation for provider-agnostic AI integrations
- JJWT 0.13.0
- Lombok
- Maven multi-module build

### Data and Infrastructure

- PostgreSQL, with a separate database per service
- Docker for local PostgreSQL infrastructure
- Redis for planned caching and short-lived state
- Apache Kafka for planned asynchronous domain events
- Spring Cloud Gateway for the planned entry-point service
- Eureka and Config Server for planned service discovery and central configuration
- Docker and Docker Compose for future service containerization

### Frontend and AI

- React 19 frontend planned
- AI capabilities planned behind provider-independent service interfaces
- MCP-compatible tools planned to work across supported AI providers rather than being coupled to one model vendor

## Repository Structure

```text
.
├── pom.xml                  # Parent build and dependency management
├── .env.example             # Local environment variable template
├── cloud/                   # Config server, discovery, and gateway modules
├── common-lib/              # Shared DTOs, domain enums, and common types
├── common-web/              # Security auto-config and global exception handling
└── services/
    ├── pom.xml              # Business-service module aggregator
    ├── userservice/         # Authentication and user management - :8081
    ├── companyservice/      # Company profiles and administration - :8082
    ├── jobservice/         # Jobs, categories, skills, tags, and search - :8083
    └── resumeservice/       # Resumes and resume sections - :8084
```

## Current Modules

### User Service

- Port: `8081`
- Database: `smart_job_user`
- Responsibilities:
  - Signup and login
  - BCrypt password handling
  - RSA-signed JWT access tokens
  - User lookup and profile updates
  - User activation and suspension

### Company Service

- Port: `8082`
- Database: `smart_job_company`
- Responsibilities:
  - Company creation and profile management
  - Ownership checks
  - Verification, suspension, and deactivation
  - Company eligibility and status operations

### Job Service

- Port: `8083`
- Database: `smart_job_job`
- Responsibilities:
  - Job CRUD and status updates
  - Job searching and filtering
  - Job categories
  - Job skills and tags
  - Duplicate detection
  - Company-service integration through Spring `RestClient`

### Resume Service

- Port: `8084`
- Database: `smart_job_resume`
- Responsibilities:
  - Resume creation and default-resume management
  - Personal information and summaries
  - Education, work experience, and projects
  - Skills, languages, certifications, and awards

### Planned Services

| Service | Port | Database | Intended responsibility |
|---|---:|---|---|
| Application Service | `8085` | `smart_job_application` | Job applications, application status, and history |
| Preference Service | `8086` | `smart_job_preference` | Candidate, recruiter, search, and notification preferences |
| AI Service | `8087` | `smart_job_ai` | Matching, resume feedback, generation, and MCP tools |
| Notification Service | `8088` | `smart_job_notification` | Email, in-app, and asynchronous notifications |

These services and Kafka/Redis integrations are planned; the ports and databases are reserved in `.env.example` but should not be assumed to exist until their modules are implemented.

## Shared Modules

### `common-lib`

Contains shared DTOs, request/response models, and domain enums used across service boundaries. Examples include user roles and statuses, company metadata, job types and work modes, resume templates, and resume proficiency values.

### `common-web`

Provides shared HTTP and security behavior, including:

- JWT public-key loading and decoding
- Role-based authorization support
- Security auto-configuration
- JWT authentication and access-denied handlers
- Global exception and REST error handling

## API Surface

The services expose versioned REST endpoints under `/api/v1`.

Examples:

| Service | Example endpoints |
|---|---|
| User | `/api/v1/auth/signup`, `/api/v1/auth/login`, `/api/v1/users` |
| Company | `/api/v1/companies` |
| Job | `/api/v1/jobs`, `/api/v1/jobs/search`, `/api/v1/job-categories`, `/api/v1/skills`, `/api/v1/job-tags` |
| Resume | `/api/v1/resumes`, `/api/v1/resumes/{resumeId}/education`, `/api/v1/resumes/{resumeId}/projects` |

Endpoint implementations and authorization rules remain the source of truth. APIs may change while the project is under active development.

## Prerequisites

- JDK 25
- Maven 3.9+
- Docker and Docker Compose
- PostgreSQL databases reachable through Docker or locally
- Git

## PostgreSQL Setup

PostgreSQL is currently expected to run separately, commonly through Docker. A database is pre-created for each service, rather than all services sharing a database:

```sql
CREATE DATABASE smart_job_user;
CREATE DATABASE smart_job_company;
CREATE DATABASE smart_job_job;
CREATE DATABASE smart_job_resume;
CREATE DATABASE smart_job_application;
CREATE DATABASE smart_job_preference;
CREATE DATABASE smart_job_ai;
CREATE DATABASE smart_job_notification;
```

The application, preference, AI, and notification databases are reserved for planned services. They do not need to be created until the corresponding modules are implemented unless Docker initialization or future Compose configuration requires them in advance.

Example Docker container setup:

```bash
docker run --name smart-job-postgres \
  -e POSTGRES_USER=smartjobs \
  -e POSTGRES_PASSWORD='CHANGE_ME' \
  -p 5432:5432 \
  -d postgres:16
```

After changing `DB_USERNAME` or `DB_PASSWORD` in `.env`, use matching PostgreSQL container credentials. Create each required database inside the running container:

```bash
docker exec -it smart-job-postgres psql -U smartjobs -d postgres
```

The Docker container is infrastructure only. Databases must be initialized separately unless a future Docker Compose or initialization script creates them automatically.

## Environment Configuration

Copy `.env.example` to `.env`:

```bash
cp .env.example .env
```

Update `DB_PASSWORD`, key paths, and provider credentials before running the project. The root `.env` is ignored by Git.

The current services load a local `.env` file from the process working directory and expose its values as JVM properties. Environment variables supplied by the operating system or deployment platform take precedence over file values.

### Active Backend Variables

- `APP_ENV`: deployment/local environment label
- `DB_USERNAME` and `DB_PASSWORD`: shared PostgreSQL credentials currently consumed by the implemented services
- `DB_HOST` and `DB_PORT`: Docker/local PostgreSQL template values for future central connection configuration
- `JPA_DDL_AUTO`: Hibernate schema behavior; use `update` locally and migration tooling in production
- `USER_DB_URL`, `COMPANY_DB_URL`, `JOB_DB_URL`, and `RESUME_DB_URL`: implemented service database URLs
- `USER_SERVICE_PORT`, `COMPANY_SERVICE_PORT`, `JOB_SERVICE_PORT`, and `RESUME_SERVICE_PORT`: implemented HTTP ports
- `COMPANY_SERVICE_URL`: synchronous company-service base URL used by the job service
- `JWT_KEY_DIRECTORY`, `JWT_PRIVATE_KEY_PATH`, and `JWT_PUBLIC_KEY_PATH`: RSA key storage and overrides
- `CONFIG_SERVER_URL` and `EUREKA_SERVER_URL`: reserved Spring Cloud infrastructure URLs

### Planned Infrastructure Variables

The following variables are templates for modules that are not currently running:

- `APPLICATION_*`, `PREFERENCE_*`, `AI_*`, and `NOTIFICATION_*`: planned service ports and databases
- `REDIS_HOST`, `REDIS_PORT`, and `REDIS_PASSWORD`: planned Redis connection settings
- `KAFKA_BOOTSTRAP_SERVERS`: planned Apache Kafka brokers
- `GATEWAY_PORT`: planned Spring Cloud Gateway listener
- `FRONTEND_PORT` and `FRONTEND_ORIGIN`: planned React 19 client settings
- `AI_PROVIDER`, `AI_API_BASE_URL`, `AI_API_KEY`, and `AI_MODEL`: provider-neutral AI placeholders
- `MCP_ENABLED` and `MCP_SERVER_URL`: planned MCP integration settings

No application should depend on these planned variables until the corresponding module and dependency are implemented.

Never commit real passwords, private keys, provider credentials, or production tokens. Use `.env.example` for non-secret templates and an external secret manager for deployments.

## Building the Project

From the repository root:

```bash
mvn clean install
```

Build without running tests:

```bash
mvn clean package -DskipTests
```

Build only one service and its required modules:

```bash
mvn -pl services/jobservice -am clean package -DskipTests
```

## Running the Services

Run from the repository root so dotenv can resolve the root `.env` file.

### User Service

```bash
mvn -pl services/userservice -am spring-boot:run
```

`http://localhost:8081`

### Company Service

```bash
mvn -pl services/companyservice -am spring-boot:run
```

`http://localhost:8082`

### Job Service

```bash
mvn -pl services/jobservice -am spring-boot:run
```

`http://localhost:8083`

### Resume Service

```bash
mvn -pl services/resumeservice -am spring-boot:run
```

`http://localhost:8084`

Actuator health endpoints are configured with access at:

```text
/actuator/health
/actuator/health/liveness
/actuator/health/readiness
```

## Security Model

- Signup and login are exposed without authentication.
- Protected API endpoints validate RSA JWT access tokens.
- Services use the shared public key configured by `JWT_PUBLIC_KEY_PATH`.
- The user service generates or loads RSA key material and issues short-lived access tokens.
- Role authorization is supported through shared Spring Security configuration and `@AllowedRoles`.
- Unknown JSON properties are rejected in the current service configuration.

Production deployments should externalize private keys, rotate JWT keys, configure HTTPS, restrict CORS, and use a secret store rather than a local `.env` file.

## Planned Microservice Integration

Future infrastructure work should introduce:

- Spring Cloud API Gateway for routing and cross-cutting concerns
- Eureka discovery for dynamic service lookup
- Spring Cloud Config for environment-specific configuration
- Kafka producers and consumers for service events
- Redis-backed caching and throttling
- React 19 API clients and role-based UI flows
- AI service interfaces using Spring AI BOM support
- AI-provider adapters that are interchangeable through configuration
- MCP tool registration and authorization for AI-enabled operations
- Notification delivery driven by application and preference events

Kafka and Redis are architectural targets, not current runtime dependencies. The AI integration should remain provider-agnostic so OpenAI-compatible, local, Azure, or other model providers can be selected without rewriting domain services.

## Development Guidelines

- Keep service data ownership isolated by database.
- Add shared contracts to `common-lib` only when they are stable across services.
- Keep security, exception handling, and repeated web behavior in `common-web`.
- Use REST `RestClient` for current synchronous service calls; migrate cross-service behavior to domain events where eventual consistency is acceptable.
- Preserve `/api/v1` versioning during public API changes.
- Validate request bodies and expose consistent error responses.
- Do not add direct dependencies between business databases.
- Use `update` only for local development; use migration tooling for managed environments.
- Keep Docker infrastructure and service startup instructions in this README or Compose files as they are added.

## Testing

Run all tests from the repository root:

```bash
mvn test
```

Run tests for one module:

```bash
mvn -pl services/userservice test
```

## Roadmap

1. Add Application and Preference services.
2. Add Config Server and Eureka Server modules.
3. Add API Gateway and route existing services through it.
4. Add Docker Compose for PostgreSQL, Redis, Kafka, and all application services.
5. Add notification and application-event workflows.
6. Add Redis caching and rate limiting.
7. Add Kafka-based domain event contracts and consumer support.
8. Add the React 19 frontend.
9. Add AI matching and resume-assistance services.
10. Add provider-independent MCP tools and AI-provider adapters.

## Contributing

1. Create a focused feature branch.
2. Keep changes isolated to the affected service and shared modules.
3. Run module tests and the full Maven build before opening a merge request.
4. Document new environment variables and database requirements.
5. Update this README whenever a service or infrastructure component moves from planned to implemented.
