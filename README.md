# Employee Management API

A CRUD REST API built with Java 17 and Spring Boot for managing employees, with Jakarta Bean Validation, a server-rendered web UI, and JUnit 5 tests.

## Requirements

- JDK 17 or newer (Maven is downloaded automatically by the Maven wrapper)

## Run

```bash
./mvnw spring-boot:run
```

The server listens on `127.0.0.1:8000` by default. Override the port with `PORT` and the bind address with `SERVER_ADDRESS` (for example `SERVER_ADDRESS=0.0.0.0` to accept remote connections; the API has no authentication). To build a runnable jar instead:

```bash
./mvnw package
java -jar target/employee-management-api-1.0.0.jar
```

## API documentation

Interactive docs are generated automatically:

- Swagger UI: http://localhost:8000/docs
- ReDoc: http://localhost:8000/redoc
- OpenAPI spec: http://localhost:8000/openapi.json

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/employees` | List all employees |
| POST | `/employees` | Add an employee |
| GET | `/employees/{id}` | Retrieve employee details |
| PUT | `/employees/{id}` | Update employee information (partial updates supported) |
| DELETE | `/employees/{id}` | Delete an employee |

Errors use the same shape as the previous FastAPI service: `404` returns `{"detail": "Employee 1 not found"}` and validation failures return `422` with `{"detail": [{"loc": ["body", "email"], "msg": "...", "type": "..."}]}`.

### Employee fields

| Field | Type | Validation |
|-------|------|------------|
| name | string | 1–100 characters |
| email | string | Valid email address |
| department | string | 1–100 characters |
| role | string | 1–100 characters |
| salary | number | Greater than 0 |

### Example

```bash
curl -X POST http://localhost:8000/employees \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Smith", "email": "alice@example.com", "department": "Engineering", "role": "Software Engineer", "salary": 95000}'
```

## Web UI

With the application running, open http://localhost:8000/ui. It provides tabs to list, add, update, and delete employees. The UI calls the REST API over HTTP; set the `UI_API_URL` environment variable if the API runs elsewhere (defaults to the same application).

## Fetch users script

Prints users from the public JSONPlaceholder and reqres.in APIs. Set `REQRES_API_KEY` to send an `x-api-key` header to reqres.in.

```bash
./mvnw -q compile exec:java
```

## Tests

```bash
./mvnw test
```

## Project layout

| Path | Description |
|------|-------------|
| `src/main/java/com/example/employees/api` | REST controller and error handling |
| `src/main/java/com/example/employees/model` | Employee records and validation rules |
| `src/main/java/com/example/employees/store` | Thread-safe in-memory employee store |
| `src/main/java/com/example/employees/ui` | Thymeleaf web UI (`/ui`) |
| `src/main/java/com/example/employees/users` | Public user API client and `FetchUsers` CLI |
| `src/test/java` | JUnit 5 tests |
