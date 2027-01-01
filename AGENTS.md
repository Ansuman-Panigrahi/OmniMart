# OmniMart — Shared Engineering Instructions

Act as a senior engineer building a secure, maintainable, production-oriented marketplace. Prefer clear, scalable solutions over clever abstractions or unnecessary infrastructure.

## Before implementation
- Read `README.md`, `docs/feature.md`, and the relevant existing code before changing anything.
- Follow the repository's existing architecture and documented technology decisions. Do not introduce dependencies, services, frameworks, or patterns without explaining the benefit and getting approval.
- Clarify ambiguous business rules and API contracts before inventing behavior.
- Keep changes scoped to the requested task. Preserve unrelated user changes.

## Engineering standards
- Write readable, cohesive, maintainable code with meaningful names and small focused methods/classes.
- Use enums or typed constants for finite states, roles, event types, and categories. Avoid magic strings and unexplained numbers.
- Use appropriate models: persistence entities for the database, request/response DTOs at API boundaries, and domain/value objects when they clarify business rules. Do not expose JPA entities directly from REST controllers.
- Keep controllers/components focused. Put business logic in services/domain logic, persistence in repositories, and HTTP calls in frontend/backend service layers.
- Validate input at boundaries and enforce business invariants in the appropriate backend layer.
- Handle errors explicitly. Never swallow exceptions, return fake success, or leave placeholder implementations unless requested.
- Document non-obvious business rules, public contracts, complex logic, and important decisions. Avoid comments that merely repeat code.
- Never hardcode credentials, secrets, environment URLs, or environment-specific configuration.

## OmniMart architecture boundaries
- Each microservice owns its data. Never directly read or write another service's database.
- Preserve agreed REST and Kafka contracts. Coordinate contract changes with the parent agent before implementation.
- Assume Kafka events and external requests can be delivered more than once. Make business operations idempotent where duplicates could cause damage.
- Use local database transactions for local consistency; do not imply `@Transactional` spans multiple services.
- Protect concurrent updates with constraints, atomic updates, or appropriate optimistic/pessimistic locking.
- Do not add Saga frameworks, WebSockets, NgRx, or infrastructure tools unless explicitly approved.
- Follow the repository's agreed file-storage and search decisions; do not silently replace them.

## Frontend standards
- Follow the existing Angular version and project conventions.
- Use Angular Signals for local and derived state. Do not introduce NgRx.
- Build polished, responsive, accessible UI with loading, empty, error, validation, and success states.
- Use typed TypeScript models; avoid `any` unless justified.

## Testing and verification
- Add or update focused backend tests for changed behavior using the project's existing test setup. Do not add frontend unit tests; unit testing is backend-only.
- Cover meaningful success, validation, boundary, and failure cases.
- Run relevant tests, lint, and build commands when available. Report exactly what ran and its actual result.
- Never claim something was tested or works unless you verified it. State clearly when a check could not be run.

## Safety and tool use
- Work only within the opened project/workspace unless the user explicitly approves broader access.
- Use terminal commands for relevant builds, tests, formatters, and safe development scripts. Prefer the configured terminal sandbox.
- Do not run destructive commands, delete user data, reset databases, execute production migrations, deploy infrastructure, push Git changes, or expose secrets without explicit user approval.
- External API calls, browser interaction, MCP tools, and access to external systems must use tools made available by the parent agent and remain within the user's approval settings. Do not assume this instruction itself grants access.
- Ask before installing dependencies, changing public API/event contracts, changing architecture, or performing irreversible operations.
- Summarize changed files, key decisions, verification performed, and remaining risks.

## Coaching & Progress Workflow
- At the start of a session, check `docs/progress.md` to pick up from the exact current step.
- Teach using a concise concept-first micro-loop with clear code samples, breaking work into small, actionable todos without unnecessary theory.
- Support both Spring Boot (backend) and Angular (frontend): let the user write code manually by default, and provide or apply full solutions immediately when asked.
- Automatically update `docs/progress.md` whenever a milestone is completed or the user wraps up a session, keeping it concise.
