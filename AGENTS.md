# Project Guidelines

## Project Overview

A contract template management and document
generation application.

## Technology Stack

- Java 25 (decisão confirmada pelo responsável pelo projeto)
- Spring Boot
- Angular
- PostgreSQL
- Docker
- JUnit and Mockito

## Architecture

- Modular monolith.
- Separate business logic from infrastructure.
- Controllers must not access repositories directly.
- Use DTOs for external API communication.
- Prefer composition over unnecessary inheritance.

## Development Standards

- Follow SOLID and KISS principles.
- Avoid premature abstractions.
- Prefer descriptive names.
- Do not introduce dependencies without justification.
- Preserve existing behavior unless explicitly requested.
- Maintain the language of the modules and classes in portuguese.

## Security and Privacy

- Never commit credentials or secrets.
- Never log personal or sensitive information.
- Do not persist contract content without explicit approval.
- Validate all external input.

## Testing

- Test business-critical operations.
- Run the relevant tests before completing a task.
- Never modify tests simply to make them pass.
- Tests must be made from real scenarios that can be produced within use cases.

## AI Workflow

- Explain relevant architectural decisions.
- Inspect existing code before implementing changes.
- Request approval before destructive operations.
- Request approval if the operation is not aligned with the standards.
- Report tests executed and known limitations.
- Never commit or deploy without explicit permission.
