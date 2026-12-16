# Agent Rules

- Follow standard Java coding conventions (Google Java Style / Oracle conventions).
- Target Java 17 and Spring Boot 3; build with the Maven wrapper (`./mvnw`).
- Use explicit types in public method signatures and validate request input with Jakarta Bean Validation.
- Add exception handling; map errors to meaningful HTTP responses.
- Avoid hardcoded credentials; read secrets from environment variables.
- Run tests (`./mvnw test`) before completing a task.
