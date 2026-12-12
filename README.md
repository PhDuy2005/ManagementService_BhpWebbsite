# BHP Website — Management Service

**English** · [Tiếng Việt](README.vi.md)



Core business service for tutoring-center administration. It owns student and user identity, learning operations and internal administrative data, and provides student resolution to Exam Service over gRPC.

[System architecture and integration documentation](https://github.com/PhDuy2005/DoAn1_BhpWebsite)

## Features

- Authentication, JWT issuance and user management.
- Student registration, grade and study-period configuration.
- Study weeks, lessons, timetable templates and attendance records.
- Online lectures, learning files, costs, penalty tags and employee RA templates.
- Student resolution by school year and student ID via `StudentResolverService.ResolveStudents`.

## Technology stack

Java 17 · Spring Boot 4.0.5 · Spring Security · OAuth2 Resource Server · Spring Data JPA · MySQL · gRPC · Apache POI · Gradle

## Integrated deployment

Use the [DoAn1_BhpWebsite](https://github.com/PhDuy2005/DoAn1_BhpWebsite) repository for the complete system and shared Docker Compose configuration.

```bash
git clone --recurse-submodules https://github.com/PhDuy2005/DoAn1_BhpWebsite.git
cd DoAn1_BhpWebsite
cp .env.example .env
# Edit development settings before running.
docker compose up --build -d
```

## Local development

The Gradle protobuf source set reads `../proto/management/v1` from the parent repository. Clone the integration repository with submodules, initialize the `da1` database (see its `db-dump/da1.sql`), export configuration variables and run `./gradlew bootRun` in `ManagementService/`. Windows: `./gradlew.bat bootRun`.

## Configuration

| Variable | Local default / guidance |
| --- | --- |
| `MANAGEMENT_SERVER_PORT` | 8081 |
| `MANAGEMENT_GRPC_SERVER_PORT` | 9092 |
| `MANAGEMENT_GRPC_SERVER_ENABLED` | true |
| `MANAGEMENT_DB_URL` | jdbc:mysql://localhost:3306/da1 |
| `MANAGEMENT_DB_USERNAME` | set locally |
| `MANAGEMENT_DB_PASSWORD` | set locally |
| `JWT_SECRET` | shared, fresh Base64 secret |
| `MAIL_HOST / MAIL_USERNAME / MAIL_PASSWORD` | optional SMTP configuration |

Set variables in the process environment or your IDE run configuration. Docker Compose reads the root `.env` file; standalone runtimes may not automatically load it.

## API and source organization

REST groups include `/api/v1/auth`, `/api/v1/users`, `/api/v1/grades`, `/api/v1/study-weeks`, `/api/v1/lessons`, `/api/v1/attendances` and `/api/v1/learning-files`. Browse the gateway Swagger UI for the exact methods and schemas. The gRPC contract is defined in the [shared student resolver proto](https://github.com/PhDuy2005/DoAn1_BhpWebsite/blob/main/proto/management/v1/student_resolver.proto).

Application source is under `src/main/java/com/DoAn1/ManagementService/`, with REST controllers and a dedicated gRPC controller. Database credentials, JWT secrets and SMTP credentials must remain outside source control.

## Build and checks

```bash
./gradlew clean build
```

These commands are configured or derived from the project build/CI setup; they have not been executed as part of this documentation draft.
