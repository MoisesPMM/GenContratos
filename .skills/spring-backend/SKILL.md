---
name: spring-endpoint
description: >
  Implement or modify Spring Boot REST endpoints,
  including validation, DTOs, business logic,
  authorization and automated tests.
---

# Spring REST Endpoint

## Objective

Implement consistent and maintainable REST APIs
following the project architecture.

## Workflow

1. Inspect existing controllers and services.
2. Identify the business requirements.
3. Define request and response DTOs.
4. Implement input validation.
5. Implement the business logic.
6. Expose the endpoint through a controller.
7. Verify authentication and authorization.
8. Implement automated tests.
9. Run the relevant test suite.
10. Summarize the implementation.
11. Create logs for complex implementations

## Constraints

- Do not expose JPA entities directly.
- Do not implement business logic in controllers.
- Avoid unnecessary database queries.
- Follow existing exception handling conventions.
- Do not introduce new dependencies without approval.
- Use correctly the spring boot framework tools.

## Validation

- Verify HTTP status codes.
- Verify invalid input handling.
- Verify authorization requirements.
- Check for potential N+1 queries.
- Run ./mvnw test from the backend directory.

## Output

Report:

- Modified files.
- Architectural decisions.
- Tests executed.
- Remaining risks or limitations.
