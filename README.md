# Task Tracker API

A REST API for keeping track of tasks, built with Spring Boot and PostgreSQL. You can create, update, complete and delete tasks, filter by status, and list anything that's overdue.

## What it does

- CRUD endpoints for tasks, returning JSON
- Validates input (a title is required, length limits on text) and returns clear error messages instead of stack traces
- Returns proper status codes: `201` on create, `204` on delete, `400` for bad input, `404` for missing tasks
- Stores tasks in PostgreSQL using Spring Data JPA. The table is created automatically on first run
- 18 tests covering the repository, the service and the web layer

## Built with

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- PostgreSQL 17
- JUnit 5, Mockito and MockMvc for testing, with an in-memory H2 database so tests don't need PostgreSQL

## Project layout

```
src/main/java/com/tasktracker/
    TaskTrackerApplication.java   entry point
    task/
        Task.java                 the entity (one row in the tasks table)
        TaskRepository.java       database queries
        TaskService.java          the rules: find, create, update, delete
        TaskController.java       maps HTTP requests to the service
        TaskRequest.java          what clients send, with validation rules
        TaskNotFoundException.java
        ErrorHandler.java         turns exceptions into JSON errors
src/test/java/...                 repository, service and controller tests
```

## Setup

You need Java 21 and PostgreSQL. Maven doesn't need installing, the `mvnw` wrapper downloads it.

Create the database and user (from `psql` as the `postgres` user):

```sql
CREATE USER tasktracker WITH PASSWORD 'tasktracker';
CREATE DATABASE tasktracker OWNER tasktracker;
```

To use a different database, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` before starting the app.

## Running

```bash
./mvnw spring-boot:run          # macOS / Linux
.\mvnw.cmd spring-boot:run      # Windows
```

The API runs on `http://localhost:8080`.

## Endpoints

| Method | Path                  | What it does                                      |
|--------|-----------------------|---------------------------------------------------|
| GET    | `/tasks`              | List all tasks. Add `?done=true` or `?done=false` to filter |
| GET    | `/tasks/overdue`      | Unfinished tasks whose due date has passed        |
| GET    | `/tasks/{id}`         | Get one task                                      |
| POST   | `/tasks`              | Create a task                                     |
| PUT    | `/tasks/{id}`         | Update a task                                     |
| PATCH  | `/tasks/{id}/done`    | Mark a task as done                               |
| DELETE | `/tasks/{id}`         | Delete a task                                     |

A task body looks like this. Only `title` is required, and `done` is only used when updating:

```json
{
    "title": "Write README",
    "description": "Setup steps and endpoints",
    "dueDate": "2026-12-20",
    "done": false
}
```

### Examples

```bash
curl -X POST localhost:8080/tasks -H "Content-Type: application/json" -d '{"title": "Write README", "dueDate": "2026-12-20"}'
curl localhost:8080/tasks
curl -X PATCH localhost:8080/tasks/1/done
curl -X DELETE localhost:8080/tasks/1
```

Errors come back as JSON:

```
GET /tasks/999          ->  404  {"error": "No task with id 999"}
POST /tasks {"title":""} ->  400  {"error": "title is required"}
```

## Tests

```bash
./mvnw test
```
