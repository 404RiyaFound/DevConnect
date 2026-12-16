# DevConnect

A RESTful backend application built using Spring Boot and PostgreSQL that allows developers to connect, manage their profiles, and collaborate on projects.

## Tech Stack

- **Language:** Java
- **Framework:** Spring Boot
- **Database:** PostgreSQL
- **ORM:** Spring Data JPA / Hibernate
- **Build Tool:** Maven
- **API Testing:** Postman

## Features

### Developer Management
- Create developer profiles.
- Retrieve all developers.
- Retrieve a developer by ID.
- Update developer details using PUT.
- Partially update developer details using PATCH.
- Delete developer profiles.
- Search developers by skill.
- Associate developers with multiple skills.

### Project Management
- Create projects with an owner.
- Retrieve all projects.
- Retrieve a project by ID.
- Update project details using PUT.
- Partially update project details using PATCH.
- Delete projects.
- Search projects by technology or skill.
- Retrieve projects associated with a developer.
- Associate multiple developers with a project using project memberships.

### Database
- PostgreSQL persistence.
- JPA entity relationships.
- Automatically generated entity IDs.
- Creation and update timestamps.
- DTO-based request and response handling.

## Project Structure

```text
devconnect/
├── src/
│   └── main/
│       ├── java/com/example/devconnect/
│       │   ├── controller/
│       │   ├── dto/
│       │   │   ├── developer/
│       │   │   └── project/
│       │   ├── model/
│       │   ├── repository/
│       │   ├── service/
│       │   │   └── Impl/
│       │   └── DevconnectApplication.java
│       └── resources/
│           └── application.properties
├── pom.xml
└── README.md
```

## Prerequisites

- Java (use the version configured in `pom.xml`).
- PostgreSQL.
- Maven.

## Setup Instructions

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd devconnect
```

### 2. Create the PostgreSQL database

Open PostgreSQL and execute:

```sql
CREATE DATABASE devconnect;
```

### 3. Configure database credentials

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnect
spring.datasource.username=YOUR_POSTGRES_USERNAME
spring.datasource.password=YOUR_POSTGRES_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace the username and password with your local PostgreSQL credentials.

**Important:** Do not commit actual passwords or other secrets to GitHub.

### 4. Run the application

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Endpoints

Base URL: `http://localhost:8080`

### Developer APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/developers` | Retrieve all developers |
| GET | `/api/v1/developers/{id}` | Retrieve developer by ID |
| GET | `/api/v1/developers/search?skill={skill}` | Search developers by skill |
| POST | `/api/v1/developers` | Create developer |
| PUT | `/api/v1/developers/{id}` | Fully update developer |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |
| DELETE | `/api/v1/developers/{id}` | Delete developer |

### Project APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/projects` | Retrieve all projects |
| GET | `/api/v1/projects/{id}` | Retrieve project by ID |
| GET | `/api/v1/projects/search?skill={skill}` | Search projects by skill |
| GET | `/api/v1/projects/developers/{id}` | Retrieve projects associated with a developer |
| POST | `/api/v1/projects` | Create project |
| PUT | `/api/v1/projects/{id}` | Fully update project |
| PATCH | `/api/v1/projects/{id}` | Partially update project |
| DELETE | `/api/v1/projects/{id}` | Delete project |

## Data Transfer Objects (DTOs)

The application uses DTOs to separate API request/response structures from database entities.

Developer DTOs:
- `CreateDeveloperRequestDTO`
- `UpdateDeveloperRequestDTO`
- `PatchDeveloperRequestDTO`
- `DeveloperResponseDTO`

Project DTOs:
- `CreateProjectRequestDTO`
- `UpdateProjectRequestDTO`
- `PatchProjectRequestDTO`
- `ProjectResponseDTO`

PATCH requests update only the supplied fields. Omitted or null fields are treated as unchanged, while explicitly supplied empty relationship lists can clear existing associations.

## Testing

The APIs were tested using Postman.

Tested functionality includes:

- Developer and project creation.
- Retrieving all records and individual records.
- PUT and PATCH operations.
- Deletion and missing-resource responses.
- Skill-based searches, including searches with no matches.
- Retrieving projects associated with a developer.
- Project ownership and member relationships.
- PostgreSQL persistence after restarting the application.

## Future Improvements

- Global exception handling.
- Authentication and authorization.
- Pagination and sorting.
- API documentation using Swagger/OpenAPI.
- More comprehensive automated tests.

## Author

Developed as part of the DevConnect backend lab project.