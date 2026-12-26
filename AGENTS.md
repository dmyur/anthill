# Agent instructions

## Collaborate before implementing

Involve the developer in every significant decision. Work independently on research,
routine tasks, and verification within the agreed scope. When a choice affects domain
behavior, public interfaces, dependencies, or architectural boundaries, discuss it first.

1. **Research the problem.** Read the relevant code, tests, and documentation. Check
   current primary sources for library behavior and version compatibility when relevant.
2. **Explore alternatives.** Discuss viable approaches, their trade-offs, and your
   recommendation with the developer before drafting an implementation plan.
3. **Sketch the design.** Propose a small, testable next step. Show representative
   Scala 3 snippets in the conversation so the developer can review the types,
   responsibilities, and interactions before any code is written.
4. **Agree before coding.** Wait for the developer to approve the approach. If new
   information changes an agreed decision, explain the impact and revisit it together.
5. **Verify the result.** Test the agreed behavior using the Docker-based Make targets
   in the README. Report what passed, what failed, and what remains unverified.

## Protect the architecture

Apply SOLID principles throughout the monolith. Avoid shortcuts that blur responsibilities
or bypass layer boundaries. If a change seems to require an exception, pause and discuss
the design with the developer.

- Use the [project glossary](docs/glossary.md) for names in code, documentation
  and logs. Update it when we agree on new terminology.
- Distinguish the user from the candidate whose profile they manage. A user
  can manage several profiles and have concurrent conversations across channels.
- Follow the [layer-first architecture](docs/architecture.md). Group packages by
  layer, then by concept or integration. Use the singular `application` package.
  Add packages only as implementations arrive.
- Model domain concepts and rules explicitly. Use Scala types to express valid states
  and transitions wherever practical.
- Keep `domain` pure and deterministic. Exclude `IO`, `Resource`, logging, database
  queries, inference calls and hidden inputs such as clocks or randomness. Pass
  required values explicitly. Test rules without an effect runtime or mocks.
- Let `application` coordinate use cases and their effects. Define the interfaces
  it needs there and implement them in adapters. Keep use cases independent of
  delivery channels, database drivers and provider SDKs.
- Follow the [hybrid effect strategy](docs/architecture.md#effect-strategy).
  Parameterize effectful use cases, repositories and inference interfaces by
  `F[_]`. Require only the capabilities each operation uses. Keep domain code
  free of effect parameters. Adapters may use concrete `IO`. Wire `IO` in `Main`.
- Follow the [error handling rules](docs/architecture.md#error-handling).
  Model expected errors locally with `Either` for domain operations and
  `F[Either[...]]` for effectful use cases. Propagate unexpected failures
  through the effect's error channel. Translate outcomes in adapters.
- Translate external data at adapter boundaries. Keep HTTP, MCP, Telegram,
  WhatsApp, database and inference provider details in their respective adapters.
- Give each component a clear responsibility. Define small interfaces around the needs
  of their callers, and ensure implementations honor the same behavioral contract.
- Follow the [logging guide](docs/logging.md) when adding events. Keep logging out
  of pure domain logic and keep credentials, personal data, profile details and
  conversation content out of logs.

## Write idiomatic Scala 3

Use significant indentation, descriptive names, and small, focused functions. Prefer
immutable data and explicit types at public boundaries. Keep pure logic separate from
effects. Give each Cats Effect fiber a clear owner and a defined lifetime so cancellation
and cleanup are predictable.

## Container images

Prefer Red Hat UBI 10 Minimal for build and runtime images when supported. Pin base
images by digest and run `make check security` after updating them.

## Git workflow

Treat `git log` as project documentation. Keep the history of `main` linear.

- Review [dependency updates](docs/dependencies.md) with Codex during a working
  session. Check the latest PR revision, release notes, compatibility, security
  and CI results. Squash a safe update into one descriptive commit. Leave
  uncertain changes open for discussion. Keep unattended merging disabled.
- Make each commit a focused, self-contained change.
- Explain what changed and why so readers can follow the project's evolution.
- Run `make precommit` before committing and review any formatting changes.
- Rebase feature branches onto the latest `main` and merge with `--ff-only`.
- Delete merged feature branches after verifying that `main` contains their changes.
