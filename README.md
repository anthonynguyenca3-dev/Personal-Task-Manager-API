# Personal Task Manager API

## Overview

The Personal Task Manager API is a RESTful application that allows users to create, retrieve, update, delete, sort, and filter their tasks.

The application uses JWT-based authentication to secure API endpoints. Users must register and log in with their email and password before accessing task management functionality.

Each user's tasks are isolated through user-based ownership enforcement, ensuring that users can only retrieve, update, and delete tasks belonging to their own accounts.

## Features

### Task Creation
- Users can create tasks by providing a title, priority, and due date.
- Newly created tasks are assigned a default status of `TO_DO`.
- Each task receives a unique database-generated ID and is associated with its owner.

### Task Retrieval
- Users can retrieve all tasks associated with their account.
- Users can retrieve an individual task using its ID.
- Users can filter tasks by status, priority, and overdue status.
- Users can sort tasks by priority in ascending or descending order.

### Task Updates
- Users can partially update task fields, including title, priority, due date, and status.
- Users can only update tasks belonging to their account.

### Task Deletion
- Users can delete tasks belonging to their account.
- Tasks belonging to other users cannot be deleted.

## Technology Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.1.1
- **Build Tool:** Gradle 9.8.1
- **Database:** MySQL
- **ORM:** Spring Data JPA / Hibernate
- **Database Migration:** Flyway
- **Security:** Spring Security, JWT, BCrypt
- **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc
- **API:** REST

## Application Architecture

The application follows a layered architecture:

- **Controller:** Handles incoming HTTP requests and returns API responses.
- **Service:** Contains business logic and coordinates application operations.
- **Repository:** Handles database access through Spring Data JPA.
- **Domain:** Contains the application's JPA entities and enums.
- **DTO:** Defines request and response objects used for data transfer.
- **Security:** Handles JWT validation, authentication, and authorization.
- **Exception:** Handles application-specific exceptions and global error responses.

## Database Configuration

The application uses MySQL for persistent data storage and Spring Data JPA with Hibernate for database operations.

Flyway manages database schema migrations, while Hibernate validates the database schema at application startup.

The application requires the following environment variables:

- `DB_PASSWORD` — MySQL database password.
- `JWT_SECRET` — Base64-encoded secret key used for JWT signing and validation.

## Authentication & Authorization

- Users must register and log in before accessing task management endpoints.
- JWT tokens are used to authenticate requests.
- Passwords are hashed using BCrypt.
- Users can only access tasks associated with their own accounts.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Login |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create task |
| PATCH | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

Task endpoints require JWT authentication.

## Installation & Setup

### Prerequisites
- Java 21
- MySQL
- Git

### Setup Instructions

1. Clone the repository:

   `git clone https://github.com/anthonynguyenca3-dev/Personal-Task-Manager-API.git`

2. Create a MySQL database named `task_manager`.

3. Configure the MySQL connection in `application-dev.properties` to match your local MySQL host, port, and username.

4. Configure the required environment variables:
   - `DB_PASSWORD`: MySQL password
   - `JWT_SECRET`: Base64-encoded JWT signing key

5. Run the application:

   `./gradlew bootRun --args='--spring.profiles.active=dev'`

6. The API will be available at `http://localhost:8080`.

Flyway manages the database migrations when the application starts.

## Running Tests

The integration tests use a separate MySQL database named `task_manager_test`. Create this database before running the tests.

The test profile requires the following environment variables:

- `DB_PASSWORD` — MySQL database password.
- `JWT_SECRET` — Base64-encoded secret key used for JWT signing and validation.

### Configure Environment Variables

**macOS / Linux:**

```bash
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=your_base64_encoded_secret
```

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_base64_encoded_secret"
```

### Run the Test Suite

After configuring the environment variables, run:

```bash
./gradlew clean test
```