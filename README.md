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
git clone https://github.com/404RiyaFound/DevConnect.git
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

Controllers accept request DTOs and return response DTOs; persistence entities are not exposed by the API.

### Developer requests

`POST /api/v1/developers` and `PUT /api/v1/developers/{id}` use the same fields. PUT replaces the developer's editable values and skills, so send the complete intended representation.

| Field | Type | Meaning |
|---|---|---|
| `name` | string | Developer name; required, 2–100 characters. |
| `email` | string | Required email address. |
| `phoneNumber` | string | Required phone number in international `+` format. |
| `bio` | string | Required biography, up to 2,000 characters. |
| `githubUrl` | string | Optional GitHub URL. |
| `linkedInUrl` | string | Optional LinkedIn URL. |
| `yearsOfExperience` | number | Required; from 0 to 60. |
| `skills` | array of strings | Skill names; defaults to an empty list. |

`PATCH /api/v1/developers/{id}` accepts the same fields, all optional. Only supplied non-null values are changed. `skills: []` clears the skills; omitted or `null` skills leave them unchanged. Since omitted and explicit `null` values are treated the same, PATCH cannot clear a nullable scalar field by sending `null`.

### Project requests

`POST /api/v1/projects` and `PUT /api/v1/projects/{id}` use these fields. PUT replaces editable project values and both relationship lists; send the complete intended representation.

| Field | Type | Meaning |
|---|---|---|
| `projectTitle` | string | Project title. |
| `description` | string | Project description. |
| `ownerId` | number | ID of the existing developer who owns the project; required. |
| `techStack` | array of strings | Technology/skill names; defaults to an empty list. |
| `githubUrl` | string | Project GitHub URL. |
| `memberIds` | array of numbers | IDs of existing project members; defaults to an empty list. The owner is not added as a separate member. |

`PATCH /api/v1/projects/{id}` accepts the same fields, all optional. Omitted or `null` fields leave the current value unchanged. Empty `techStack` or `memberIds` lists clear those relationships. The owner must be supplied as an existing developer ID when creating a project.

### Responses

| DTO | Fields |
|---|---|
| `DeveloperResponseDTO` | `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (skill names), `activeProjectCount`, `createdAt`, `updatedAt`. IDs and timestamps are server managed. |
| `ProjectResponseDTO` | `projectId`, `projectTitle`, `description`, `ownerId`, `ownerName`, `githubUrl`, `techStack` (skill names), `memberIds`, `createdAt`. IDs and timestamps are server managed. |

Relationship data is represented by skill names and developer IDs or a bounded owner summary, rather than nested entity graphs.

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
