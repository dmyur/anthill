# Server architecture

Anthill is a Scala 3 monolith with a shared domain model. Matching draws on
candidate profiles and vacancies. Organizing by layer keeps business rules
together and lets several channels invoke the same use case.

## Package layout

Under `agent.anthill`, choose the layer first, then the business concept or
integration. For example, rules for job preferences could live in `domain.profile`
and the use case that updates them in `application.profile`.
Use the singular package name `application`.

| Package or entry point | Responsibility |
| --- | --- |
| `domain` | Model business concepts, enforce invariants and decide which state transitions are valid. |
| `application` | Coordinate use cases and their effects. Define the interfaces each use case needs from external systems. |
| `http` | Adapt HTTP requests, MCP calls and messaging webhooks to use cases. Translate results into protocol responses. |
| `persistence` | Implement storage interfaces and map between stored data and domain values. |
| `inference` | Implement inference interfaces and translate provider responses into values the application understands. |
| `config` | Load and validate server settings. |
| `Main` | Wire implementations together and manage the lifetime of server resources. |

Today the server has `Main`, `config` and `http`. Add the remaining packages
when their first implementation is needed. Mirror production package paths
under `src/test/scala`.

## Dependency direction

The application depends on the domain. Inbound adapters call application use
cases. Persistence and inference adapters implement interfaces defined by the
application. This lets a use case load a candidate profile by ID without importing
a database driver. [Main](../src/main/scala/agent/anthill/Main.scala) supplies
the concrete implementations.

Keep the domain independent of the application, adapters and server configuration.
Keep transport types, database rows and provider SDK types inside their adapters.
See the [HTTP routing plan](http.md) for how the server exposes use cases.

## Domain purity

Domain code is pure and deterministic. The same inputs must produce the same
result with no observable side effects. Represent state changes with immutable
values and expected rejections with typed results such as `Either`.

Domain code never reads a clock, generates random IDs, looks up environment
variables, logs, performs I/O or starts fibers. Keep `IO`, `Resource` and other
effect types out of domain signatures and implementations. When a rule needs
the current time, the application reads the clock and passes an explicit instant
to the rule. The same principle applies to generated IDs and model assessments.

## Effect strategy

Anthill uses a hybrid approach. Use cases describe the capabilities they need,
and `Main` chooses Cats Effect `IO` when it builds the running server.

| Where | Effect choice |
| --- | --- |
| Domain | Pure Scala values and functions. No effect parameter. |
| Application use cases | Use `F[_]` for effectful operations. Require only the capabilities each use case uses. |
| Repository and inference interfaces | Parameterize the interface by `F[_]`. Returning an `F[A]` alone requires no type class constraint. |
| HTTP, persistence and inference adapters | Use concrete `IO` where convenient. An `IO` implementation can satisfy an interface such as `ProfileRepository[IO]`. |
| `Main` | Choose `IO` for the use cases, supply their dependencies and manage resources. |

### Choosing the smallest constraint

Start with the operations in the use case. Transforming a result with `map`
requires `Functor[F]`. Sequencing dependent effects with `flatMap` requires
`FlatMap[F]`. If a branch also needs `pure` to return a value, use `Monad[F]`.
Request specific capabilities such as `Clock[F]` or `LoggerFactory[F]` where
needed. See the [logging example](logging.md#add-a-log-to-a-component).

For example, a use case can load a profile, return a rejection
with `pure` or save an accepted change with `flatMap`. A repository and
`Monad[F]` suffice for those steps. The database driver may require `Async`
inside the persistence adapter. Keep that requirement local to the adapter
unless the use case itself needs it.

## Error handling

Define expected errors alongside the operation that can return them. A local
Scala 3 `enum` lets callers handle every case exhaustively. Avoid a server-wide
error hierarchy that makes callers handle unrelated failures.

| Layer | Responsibility |
| --- | --- |
| Domain | Return `Either[Rejection, A]` for a rule that can reject a proposed change. |
| Application | Return `F[Either[UseCaseError, A]]` for an effectful use case with expected failures. Include the relevant domain rejection in the use case's error type. |
| Adapter | Translate each expected error into a response appropriate to the protocol and audience. Keep HTTP status codes and user-facing messages here. |

For example, a profile update could return a typed error if the profile is
missing or the domain rejects the proposed preferences. If the database is
unreachable, the lookup failed before it could establish whether the profile
exists. Propagate that unexpected failure through the effect's error channel.

At the boundary that handles an unexpected failure, [log it once](logging.md#choose-a-level)
using safe fields and give the caller a generic response. Keep exception
messages and stack traces private.

## Automated checks

`make test` runs [ArchitectureSuite](../src/test/scala/agent/anthill/architecture/ArchitectureSuite.scala)
against compiled production classes. Tests can use `IO` to exercise generic
use cases. Rules for `domain` and `application` take effect as soon as those
packages contain production code.

- HTTP handlers cannot depend directly on persistence or inference adapters.
- Domain and application code cannot depend on adapters, server configuration,
  http4s, Ciris or JDBC.
- Domain code cannot depend on the application, Cats Effect or the server's
  logging libraries. ArchUnit also checks for calls to `Instant.now()`,
  `System.currentTimeMillis()`, `System.nanoTime()` and `UUID.randomUUID()`.
- Application code cannot depend directly on Cats Effect `IO` or its companion.

ArchUnit checks dependencies visible in JVM bytecode. Reviewers still need to
check domain determinism and whether each use case requests the smallest set
of capabilities it needs.

## Example of a profile update

Suppose a user wants to update a relative's job preferences. The same user
may be discussing their own job search in another [conversation](glossary.md#users-conversations-and-profiles).

1. A Telegram or WhatsApp adapter verifies the delivery and passes the user's
   request and conversation context to the application.
2. The use case identifies the intended profile and checks whether the user
   may update it. It loads the profile through a repository interface.
3. The domain evaluates the proposed preferences and returns either a
   rejection or an updated profile.
4. The application saves an accepted change and coordinates any
   [safe operational logging](logging.md). The adapter presents the outcome
   in the conversation where the request originated.

Test a domain rule by supplying values and asserting the result directly.
These tests need no effect runtime, database, network, wall clock or mocks.
Test orchestration separately, for example by checking that the use case
never saves a rejected change. A fake repository can record writes using
`State` for a pure simulation or `Ref[IO, ...]` for a test running in `IO`.
The chosen effect must support every capability the use case requires. Use
`IO` to exercise fiber cancellation, concurrency and resource cleanup.
Test each adapter against its external contract.
